package booking.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApplicationConfigTest {
    @TempDir
    Path tempDir;

    // Тесты используют свои файлы. Рабочий конфиг проверяет этап Configuration Check.
    @Test
    void loadsDevLimits() throws Exception {
        Path file = tempDir.resolve("dev.properties");
        Files.writeString(file, """
                app.environment=dev
                max.passengers.per.booking=2
                booking.hold.minutes=5
                """);
        ApplicationConfig config = ApplicationConfig.load(file.toString());
        assertEquals("dev", config.getEnvironment());
        assertEquals(2, config.getMaxPassengers());
        assertEquals(5, config.getHoldMinutes());
    }

    @Test
    void loadsTestLimits() throws Exception {
        Path file = tempDir.resolve("test.properties");
        Files.writeString(file, """
                app.environment=test
                max.passengers.per.booking=4
                booking.hold.minutes=15
                """);
        ApplicationConfig config = ApplicationConfig.load(file.toString());
        assertEquals("test", config.getEnvironment());
        assertEquals(4, config.getMaxPassengers());
        assertEquals(15, config.getHoldMinutes());
    }

    @Test
    void rejectsMissingFile() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ApplicationConfig.load("config/missing.properties"));
        assertTrue(error.getMessage().contains("не найден"));
    }

    @Test
    void rejectsMissingRequiredParameter() throws Exception {
        Path file = tempDir.resolve("no-limit.properties");
        Files.writeString(file, "app.environment=dev\nbooking.hold.minutes=5\n");
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ApplicationConfig.load(file.toString()));
        assertTrue(error.getMessage().contains("max.passengers.per.booking"));
    }

    @Test
    void rejectsNonNumericLimit() throws Exception {
        Path file = tempDir.resolve("text-limit.properties");
        Files.writeString(file, """
                app.environment=dev
                max.passengers.per.booking=много
                booking.hold.minutes=5
                """);
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ApplicationConfig.load(file.toString()));
        assertTrue(error.getMessage().contains("должен быть числом"));
    }

    @Test
    void rejectsZeroPassengerLimit() throws Exception {
        Path file = tempDir.resolve("zero-limit.properties");
        Files.writeString(file, """
                app.environment=test
                max.passengers.per.booking=0
                booking.hold.minutes=15
                """);
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ApplicationConfig.load(file.toString()));
        assertTrue(error.getMessage().contains("больше нуля"));
    }

    @Test
    void rejectsNegativeHoldMinutes() throws Exception {
        Path file = tempDir.resolve("bad-hold.properties");
        Files.writeString(file, """
                app.environment=dev
                max.passengers.per.booking=2
                booking.hold.minutes=-1
                """);
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ApplicationConfig.load(file.toString()));
        assertTrue(error.getMessage().contains("больше нуля"));
    }

    @Test
    void rejectsUnsupportedEnvironment() throws Exception {
        Path file = tempDir.resolve("prod.properties");
        Files.writeString(file, """
                app.environment=prod
                max.passengers.per.booking=2
                booking.hold.minutes=5
                """);
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ApplicationConfig.load(file.toString()));
        assertTrue(error.getMessage().contains("Неподдерживаемое окружение"));
    }
}
