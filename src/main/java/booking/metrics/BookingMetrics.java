package booking.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;

public class BookingMetrics {
    private final PrometheusMeterRegistry registry;
    private final Counter operations;
    private final Counter success;
    private final Counter errors;
    private final Counter created;
    private final Counter cancelled;
    private final Timer duration;

    public BookingMetrics() {
        this.registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
        this.operations = Counter.builder("application.operations")
                .description("Количество операций бронирования и отмены")
                .register(registry);
        this.success = Counter.builder("application.operations.success")
                .description("Количество успешных операций")
                .register(registry);
        this.errors = Counter.builder("application.operations.error")
                .description("Количество ошибочных операций")
                .register(registry);
        this.created = Counter.builder("booking.creations")
                .description("Количество созданных бронирований")
                .register(registry);
        this.cancelled = Counter.builder("booking.cancelled")
                .description("Количество отменённых бронирований")
                .register(registry);
        this.duration = Timer.builder("booking.duration")
                .description("Длительность операции бронирования")
                .register(registry);
    }

    public PrometheusMeterRegistry getRegistry() {
        return registry;
    }

    public String scrape() {
        return registry.scrape();
    }

    public void operation() {
        operations.increment();
    }

    public void success() {
        success.increment();
    }

    public void error() {
        errors.increment();
    }

    public void created() {
        created.increment();
    }

    public void cancelled() {
        cancelled.increment();
    }

    public Timer getDuration() {
        return duration;
    }
}