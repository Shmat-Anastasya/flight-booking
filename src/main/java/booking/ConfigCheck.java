package booking;

import booking.config.ApplicationConfig;
import booking.metrics.BookingMetrics;
import booking.model.Booking;
import booking.model.Flight;
import booking.model.Passenger;
import booking.repository.InMemorySeatRepository;
import booking.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConfigCheck {
    private static final Logger log = LoggerFactory.getLogger(ConfigCheck.class);

    public static void main(String[] args) {
        String selected = System.getenv("SELECTED_APP_ENV");
        if (selected != null && !selected.isBlank()) {
            System.out.println("Выбрано окружение: " + selected);
            System.out.println("Файл конфигурации: " + System.getProperty("app.config"));
        }
        ApplicationConfig config;
        try {
            config = ApplicationConfig.load();
        } catch (IllegalArgumentException exception) {
            System.out.println("Ошибка конфигурации: " + exception.getMessage());
            System.out.println("Проверка конфигурации не пройдена");
            System.exit(1);
            return;
        }
        String token = System.getenv("BOOKING_ADMIN_TOKEN");
        BookingService service = new BookingService(
                new InMemorySeatRepository(), new BookingMetrics(), config, token);
        Flight flight = new Flight(1, "SU100", "Москва — Сочи");
        Passenger passenger = new Passenger(1, "Анна Смирнова");

        Booking booking = service.book(flight, passenger, "12A", 1);
        log.info("Бронь на 1 пассажира разрешена окружением {}", config.getEnvironment());
        log.info("Срок удержания брони: {} мин", booking.getHoldMinutes());

        int allowed = config.getMaxPassengers();
        service.book(flight, passenger, "12B", allowed);
        log.info("Бронь на {} пассажиров разрешена", allowed);

        int tooMany = allowed + 1;
        try {
            service.book(flight, passenger, "14C", tooMany);
            log.error("Лимит пассажиров не сработал");
            System.exit(1);
        } catch (IllegalArgumentException exception) {
            log.info("Бронь отклонена: {}", exception.getMessage());
        }

        if (token == null || token.isBlank()) {
            log.error("Секрет административной отмены не передан");
            System.exit(1);
        }
        service.cancelByAdmin(booking, token);
        log.info("Секрет административной отмены получен, значение скрыто");
        System.out.println("Окружение: " + config.getEnvironment());
        System.out.println("Лимит пассажиров: " + config.getMaxPassengers());
        System.out.println("Срок удержания: " + config.getHoldMinutes());
    }
}
