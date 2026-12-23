package booking.metrics;

import booking.model.Booking;
import booking.model.Flight;
import booking.model.Passenger;
import booking.repository.SeatRepository;
import booking.service.BookingService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class MetricsServer {
    private final BookingMetrics metrics;
    private final BookingService service;
    private final SeatRepository repository;
    private final int port;
    private int nextSeat = 20;

    public MetricsServer(
            BookingMetrics metrics,
            BookingService service,
            SeatRepository repository,
            int port) {
        this.metrics = metrics;
        this.service = service;
        this.repository = repository;
        this.port = port;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/metrics", exchange -> {
            byte[] body = metrics.scrape().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set(
                    "Content-Type", "text/plain; version=0.0.4; charset=utf-8");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        server.createContext("/demo/book", exchange -> {
            Flight flight = new Flight(1, "SU100", "Москва — Сочи");
            Passenger passenger = new Passenger(nextSeat, "Пассажир " + nextSeat);
            String seat = nextSeat + "A";
            nextSeat = nextSeat + 1;
            Booking booking = service.book(flight, passenger, seat);
            writeText(exchange, "Создана бронь " + booking.getId());
        });
        server.createContext("/demo/cancel", exchange -> {
            Booking booking = repository.findById(1);
            service.cancel(booking);
            writeText(exchange, "Бронь 1 отменена");
        });
        server.createContext("/demo/error", exchange -> {
            try {
                service.cancel(null);
                writeText(exchange, "Ошибка не возникла");
            } catch (IllegalArgumentException exception) {
                writeText(exchange, exception.getMessage());
            }
        });
        server.start();
    }

    private void writeText(HttpExchange exchange, String text) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
