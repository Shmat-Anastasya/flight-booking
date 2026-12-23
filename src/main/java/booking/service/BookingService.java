package booking.service;

import booking.config.ApplicationConfig;
import booking.metrics.BookingMetrics;
import booking.model.Booking;
import booking.model.Flight;
import booking.model.Passenger;
import booking.repository.SeatRepository;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BookingService {
    private final SeatRepository repository;
    private final BookingMetrics metrics;
    private final ApplicationConfig config;
    private final String adminToken;
    private int nextId = 1;
    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    public BookingService(
            SeatRepository repository, BookingMetrics metrics, ApplicationConfig config) {
        this(repository, metrics, config, System.getenv("BOOKING_ADMIN_TOKEN"));
    }

    public BookingService(
            SeatRepository repository,
            BookingMetrics metrics,
            ApplicationConfig config,
            String adminToken) {
        this.repository = repository;
        this.metrics = metrics;
        this.config = config;
        this.adminToken = adminToken;
    }

    public Booking book(Flight flight, Passenger passenger, String seat) {
        return book(flight, passenger, seat, 1);
    }

    public Booking book(Flight flight, Passenger passenger, String seat, int passengerCount) {
        metrics.operation();
        Timer.Sample sample = Timer.start();
        if (passengerCount < 1 || passengerCount > config.getMaxPassengers()) {
            log.warn("Число пассажиров {} превышает лимит {}",
                    passengerCount, config.getMaxPassengers());
            fail(sample, new IllegalArgumentException(
                    "Число пассажиров превышает лимит " + config.getMaxPassengers()));
        }
        if (flight == null || passenger == null) {
            //рейс и пассажир указаны
            fail(sample, new IllegalArgumentException("Нужно указать рейс и пассажира"));
        }
        if (seat == null || seat.trim().isEmpty()) {
            //номер места не пустой
            fail(sample, new IllegalArgumentException("Нужно указать место"));
        }

        String normalizedSeat = seat.trim();
        Booking existing = repository.findByFlightAndSeat(flight.getId(), normalizedSeat);
        if (existing != null) {
            //проверяет есть ли уже бронь, если занято - ошиба, нет - бронь
            log.warn("Место {} уже занято", normalizedSeat);
            fail(sample, new IllegalStateException("Место " + normalizedSeat + " уже занято"));
        }

        Booking booking = new Booking(
                nextId,
                flight,
                passenger,
                normalizedSeat,
                config.getHoldMinutes(),
                passengerCount);
        log.info("Место удерживается {} мин", config.getHoldMinutes());
        nextId = nextId + 1;
        repository.save(booking);
        log.info("Место {} забронировано", normalizedSeat);
        metrics.success();
        metrics.created();
        sample.stop(metrics.getDuration());
        return booking;
    }

    public void cancelByAdmin(Booking booking, String token) {
        if (adminToken == null || adminToken.isBlank() || !adminToken.equals(token)) {
            log.error("Административная отмена отклонена: секрет неверный или не задан");
            throw new IllegalArgumentException("Нет доступа к административной отмене");
        }
        log.info("Административная отмена разрешена");
        cancel(booking);
    }

    public void cancel(Booking booking) {
        metrics.operation();
        Timer.Sample sample = Timer.start();
        if (booking == null || repository.findById(booking.getId()) == null) {
            log.error("Бронь не найдена");
            fail(sample, new IllegalArgumentException("Такая бронь не найдена"));
        }
        log.info("Бронь {} отменена", booking.getId());
        repository.delete(booking);
        metrics.success();
        metrics.cancelled();
        sample.stop(metrics.getDuration());
    }

    private void fail(Timer.Sample sample, RuntimeException exception) {
        metrics.error();
        sample.stop(metrics.getDuration());
        throw exception;
    }
}
