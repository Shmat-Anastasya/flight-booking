package booking.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApplicationConfig {
    private static final Logger log = LoggerFactory.getLogger(ApplicationConfig.class);

    private final String environment;
    private final int maxPassengers;
    private final int holdMinutes;

    public ApplicationConfig(String environment, int maxPassengers, int holdMinutes) {
        this.environment = environment;
        this.maxPassengers = maxPassengers;
        this.holdMinutes = holdMinutes;
    }

    public static ApplicationConfig load() {
        String path = System.getProperty("app.config");
        if (path == null || path.isBlank()) {
            path = System.getenv("APP_CONFIG");
        }
        if (path == null || path.isBlank()) {
            log.error("Не задан путь к конфигурации: укажите -Dapp.config или APP_CONFIG");
            throw new IllegalArgumentException("Не задан путь к файлу конфигурации");
        }
        return load(path);
    }

    public static ApplicationConfig load(String path) {
        Path file = Path.of(path);
        if (!Files.isRegularFile(file)) {
            log.error("Файл конфигурации не найден: {}", path);
            throw new IllegalArgumentException("Файл конфигурации не найден: " + path);
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        } catch (IOException exception) {
            log.error("Не удалось прочитать конфигурацию: {}", path);
            throw new IllegalArgumentException("Не удалось прочитать конфигурацию", exception);
        }
        String environment = required(properties, "app.environment");
        if (!environment.equals("dev") && !environment.equals("test")) {
            log.error("Неподдерживаемое окружение: {}", environment);
            throw new IllegalArgumentException("Неподдерживаемое окружение: " + environment);
        }
        int maxPassengers = positiveInt(properties, "max.passengers.per.booking");
        int holdMinutes = positiveInt(properties, "booking.hold.minutes");
        log.info("Загружена конфигурация окружения {}", environment);
        log.info("Лимит пассажиров: {}, срок удержания: {} мин", maxPassengers, holdMinutes);
        return new ApplicationConfig(environment, maxPassengers, holdMinutes);
    }

    private static String required(Properties properties, String name) {
        String value = properties.getProperty(name);
        if (value == null || value.isBlank()) {
            log.error("Отсутствует обязательный параметр {}", name);
            throw new IllegalArgumentException("Отсутствует обязательный параметр " + name);
        }
        return value.trim();
    }

    private static int positiveInt(Properties properties, String name) {
        String value = required(properties, name);
        int number;
        try {
            number = Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            log.error("Параметр {} должен быть числом", name);
            throw new IllegalArgumentException("Параметр " + name + " должен быть числом");
        }
        if (number <= 0) {
            log.error("Параметр {} должен быть больше нуля", name);
            throw new IllegalArgumentException("Параметр " + name + " должен быть больше нуля");
        }
        return number;
    }

    public String getEnvironment() {
        return environment;
    }

    public int getMaxPassengers() {
        return maxPassengers;
    }

    public int getHoldMinutes() {
        return holdMinutes;
    }
}
