package booking;

import booking.config.ApplicationConfig;
import booking.metrics.BookingMetrics;
import booking.metrics.MetricsServer;
import booking.model.Booking;
import booking.model.Flight;
import booking.model.Passenger;
import booking.repository.InMemorySeatRepository;
import booking.repository.SeatRepository;
import booking.service.BookingService;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        //сначала загружает конфигурацию, потом передаёт её в сервис бронирования
        ApplicationConfig config = ApplicationConfig.load();
        SeatRepository repository = new InMemorySeatRepository();
        BookingMetrics metrics = new BookingMetrics();
        BookingService service = new BookingService(repository, metrics, config);
        System.out.println("Окружение: " + config.getEnvironment());
        System.out.println("Лимит пассажиров: " + config.getMaxPassengers());
        System.out.println("Срок удержания: " + config.getHoldMinutes());

        Flight flight = new Flight(1, "SU100", "Москва — Сочи");
        Passenger anna = new Passenger(1, "Анна Смирнова");
        Passenger boris = new Passenger(2, "Борис Козлов");

        Booking first = service.book(flight, anna, "12A", config.getMaxPassengers());
        System.out.println("Оформлено: " + first);

        try {
            service.book(flight, boris, "12A");
        } catch (IllegalStateException exception) {
            System.out.println("Отклонено: " + exception.getMessage());
        }

        int tooMany = config.getMaxPassengers() + 1;
        try {
            service.book(flight, boris, "14C", tooMany);
        } catch (IllegalArgumentException exception) {
            System.out.println("Отклонено: " + exception.getMessage());
        }

        Booking second = service.book(flight, boris, "14C", 1);
        System.out.println("Оформлено: " + second);

        String token = System.getenv("BOOKING_ADMIN_TOKEN");
        if (token != null && !token.isBlank()) {
            service.cancelByAdmin(second, token);
            System.out.println("Административная отмена выполнена, секрет не выводится");
        }

        if ("true".equals(System.getProperty("app.metrics"))) {
            MetricsServer server = new MetricsServer(metrics, service, repository, 8081);
            server.start();
            System.out.println("Метрики: http://localhost:8081/metrics");
        }
    }
}
