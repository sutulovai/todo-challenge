package com.sutulovai.challenges.todo.core.service.base;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

public final class DateWindowFetcher<T> {

    private final LocalDateTime from;
    private final LocalDateTime to;
    private final Duration windowSize;
    private final int limit;

    private final FetchFunction<T> fetch;
    private final Function<T, LocalDateTime> extractDate;

    private LocalDateTime last;
    private boolean shouldContinue = true;

    public static final Duration DEFAULT_WINDOW_DURATION = Duration.ofDays(1);
    public static final Integer DEFAULT_LIMIT = 200;

    public DateWindowFetcher(
        LocalDateTime from,
        LocalDateTime to,
        Duration windowSize,
        int limit,
        FetchFunction<T> fetch,
        Function<T, LocalDateTime> extractDate
    ) {
        this.from = Objects.requireNonNull(from);
        this.to = Objects.requireNonNull(to);
        this.windowSize = Objects.requireNonNull(windowSize);
        this.limit = limit;
        this.fetch = Objects.requireNonNull(fetch);
        this.extractDate = Objects.requireNonNull(extractDate);

        this.last = from;
    }

    public Stream<List<T>> streamBatches() {
        List<List<T>> result = new ArrayList<>();

        while (shouldContinue) {
            DateWindow<T> window = processBatch(new DateWindow<>(last));
            if (!window.elements().isEmpty()) {
                result.add(window.elements());
            }
        }

        return result.stream();
    }

    private DateWindow<T> processBatch(DateWindow<T> previous) {

        LocalDateTime starting = previous.elements().size() == limit
            ? extractDate.apply(previous.elements().getLast())
            : previous.to();

        LocalDateTime ending = starting.plus(windowSize).isBefore(to)
            ? starting.plus(windowSize)
            : to;

        List<T> fetched = fetch.fetch(starting, ending, limit);

        if (fetched.size() < limit) {
            last = ending;
        } else {
            last = extractDate.apply(fetched.getLast());
        }

        shouldContinue = ending.isBefore(to);

        return new DateWindow<>(starting, ending, fetched);
    }

    @FunctionalInterface
    public interface FetchFunction<T> {

        List<T> fetch(
            LocalDateTime from,
            LocalDateTime to,
            int limit
        );
    }

    public record DateWindow<T>(
        LocalDateTime from,
        LocalDateTime to,
        List<T> elements
    ) {

        public DateWindow(LocalDateTime from) {
            this(from, from, List.of());
        }
    }
}