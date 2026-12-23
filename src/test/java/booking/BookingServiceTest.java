package booking;

import booking.config.ApplicationConfig;
import booking.metrics.BookingMetrics;
import booking.model.Booking;
import booking.model.Flight;
import booking.model.Passenger;
import booking.repository.InMemorySeatRepository;
import booking.repository.SeatRepository;
import booking.service.BookingService;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingServiceTest {
    @Test
    void bookSucceedsWhenSeatIsFree() {
        SeatRepository repository = new InMemorySeatRepository();
        BookingService service = new BookingService(repository, new BookingMetrics(), testConfig());
        Flight flight = flight();
        Passenger anna = new Passenger(1, "Анна Смирнова");

        Booking booking = service.book(flight, anna, "12A");

        assertEquals(1, booking.getId());
        assertSame(flight, booking.getFlight());
        assertSame(anna, booking.getPassenger());
        assertEquals("12A", booking.getSeat());
        assertEquals(15, booking.getHoldMinutes());
        assertEquals(1, booking.getPassengerCount());
        assertSame(booking, repository.findById(1));
    }

    @Test
    void bookFailsWhenSeatIsEmpty() {
        SeatRepository repository = new InMemorySeatRepository();
        BookingService service = new BookingService(repository, new BookingMetrics(), testConfig());

        assertThrows(IllegalArgumentException.class, () ->
                service.book(flight(), new Passenger(1, "Анна Смирнова"), "   ")
        );
        assertNull(repository.findById(1));
    }

    @Test
    void bookFailsWhenSeatIsAlreadyTaken() {
        SeatRepository repository = new InMemorySeatRepository();
        BookingService service = new BookingService(repository, new BookingMetrics(), testConfig());
        Flight flight = flight();
        Flight otherFlight = new Flight(2, "SU200", "Москва — Казань");
        Passenger anna = new Passenger(1, "Анна Смирнова");
        Passenger boris = new Passenger(2, "Борис Козлов");

        service.book(flight, anna, "12A");

        assertThrows(IllegalStateException.class, () -> service.book(flight, boris, "12A"));
        assertNull(repository.findById(2));

        Booking otherSeat = service.book(flight, boris, "14C");
        assertEquals(2, otherSeat.getId());

        Booking sameSeatOtherFlight = service.book(otherFlight, boris, "12A");
        assertEquals(3, sameSeatOtherFlight.getId());
    }

    @Test
    void cancelFreesSeatForNewBooking() {
        SeatRepository repository = new InMemorySeatRepository();
        BookingService service = new BookingService(repository, new BookingMetrics(), testConfig());
        Flight flight = flight();
        Passenger anna = new Passenger(1, "Анна Смирнова");
        Passenger boris = new Passenger(2, "Борис Козлов");

        Booking booking = service.book(flight, anna, "12A");
        service.cancel(booking);

        assertNull(repository.findById(1));
        assertNull(repository.findByFlightAndSeat(flight.getId(), "12A"));

        Booking again = service.book(flight, boris, "12A");
        assertEquals("12A", again.getSeat());
        assertSame(boris, again.getPassenger());
    }

    @Test
    void bookFailsWhenPassengerCountExceedsLimit() {
        SeatRepository repository = new InMemorySeatRepository();
        BookingService service = new BookingService(
                repository, new BookingMetrics(), testConfig());

        assertThrows(IllegalArgumentException.class, () ->
                service.book(flight(), new Passenger(1, "Анна Смирнова"), "12A", 5)
        );
        assertNull(repository.findById(1));
    }

    @Test
    void adminCancelSucceedsWithCorrectToken() {
        SeatRepository repository = new InMemorySeatRepository();
        BookingService service = new BookingService(
                repository, new BookingMetrics(), testConfig(), "lab7-test-token");
        Booking booking = service.book(
                flight(), new Passenger(1, "Анна Смирнова"), "12A");

        service.cancelByAdmin(booking, "lab7-test-token");

        assertNull(repository.findById(1));
    }

    @Test
    void adminCancelFailsWithWrongToken() {
        SeatRepository repository = new InMemorySeatRepository();
        BookingService service = new BookingService(
                repository, new BookingMetrics(), testConfig(), "lab7-test-token");
        Booking booking = service.book(
                flight(), new Passenger(1, "Анна Смирнова"), "12A");

        assertThrows(IllegalArgumentException.class, () ->
                service.cancelByAdmin(booking, "wrong-token")
        );
        assertSame(booking, repository.findById(1));
    }

    private ApplicationConfig testConfig() {
        return new ApplicationConfig("test", 4, 15);
    }

    private Flight flight() {
        return new Flight(1, "SU100", "Москва — Сочи");
    }

    /*
@Test
void cancelMissingBookingWritesError() {
    SeatRepository repository = new InMemorySeatRepository();
    BookingService service = new BookingService(repository, new BookingMetrics(), testConfig());

    assertThrows(IllegalArgumentException.class, () -> service.cancel(null));
}
*/
}