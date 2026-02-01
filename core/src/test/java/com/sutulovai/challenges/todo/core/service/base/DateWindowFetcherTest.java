package com.sutulovai.challenges.todo.core.service.base;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class DateWindowFetcherTest {

    @Test
    void shouldFetchAllElementsInSingleWindow_WhenUnderLimit() {
        // given
        LocalDateTime now = LocalDateTime.now();

        List<Item> items = List.of(
            new Item(now.plusMinutes(1)),
            new Item(now.plusMinutes(2))
        );

        AtomicBoolean fetched = new AtomicBoolean(false);

        DateWindowFetcher<Item> fetcher = new DateWindowFetcher<>(
            now,
            now.plusHours(1),
            Duration.ofMinutes(10),
            10,
            (from, to, limit) -> {
                if (fetched.getAndSet(true)) {
                    return List.of();
                }
                return items;
            },
            Item::time
        );

        // when
        List<List<Item>> batches = fetcher.streamBatches().toList();

        // then
        assertThat(batches).hasSize(1);
        assertThat(batches.getFirst()).containsExactlyElementsOf(items);
    }

    @Test
    void shouldSplitIntoMultipleBatches_WhenLimitIsReached() {
        // given
        LocalDateTime now = LocalDateTime.now();

        List<Item> firstBatch = List.of(
            new Item(now.plusMinutes(1)),
            new Item(now.plusMinutes(2))
        );

        List<Item> secondBatch = List.of(
            new Item(now.plusMinutes(3))
        );

        Deque<List<Item>> responses = new ArrayDeque<>(List.of(firstBatch, secondBatch));

        DateWindowFetcher<Item> fetcher = new DateWindowFetcher<>(
            now,
            now.plusHours(1),
            Duration.ofMinutes(10),
            2,
            (from, to, limit) -> responses.isEmpty()
                ? List.of()
                : responses.removeFirst(),
            Item::time
        );

        // when
        List<List<Item>> batches = fetcher.streamBatches().toList();

        // then
        assertThat(batches).hasSize(2);
        assertThat(batches.get(0)).hasSize(2);
        assertThat(batches.get(1)).hasSize(1);
    }

    @Test
    void shouldAdvanceWindow_WhenBatchIsNotFull() {
        // given
        LocalDateTime now = LocalDateTime.now();
        List<LocalDateTime> requestedFrom = new ArrayList<>();

        DateWindowFetcher<Item> fetcher = new DateWindowFetcher<>(
            now,
            now.plusHours(2),
            Duration.ofHours(1),
            10,
            (from, to, limit) -> {
                requestedFrom.add(from);
                return List.of(); // empty → window jump
            },
            Item::time
        );

        // when
        fetcher.streamBatches().toList();

        // then
        assertThat(requestedFrom)
            .containsExactly(
                now,
                now.plusHours(1)
            );
    }

    @Test
    void shouldStop_WhenLastReachesUpperBound() {
        // given
        LocalDateTime now = LocalDateTime.now();

        List<Item> items = List.of(
            new Item(now.plusMinutes(30))
        );

        AtomicBoolean fetched = new AtomicBoolean(false);

        DateWindowFetcher<Item> fetcher = new DateWindowFetcher<>(
            now,
            now.plusMinutes(30),
            Duration.ofHours(1),
            10,
            (from, to, limit) ->
                fetched.getAndSet(true) ? List.of() : items,
            Item::time
        );

        // when
        List<List<Item>> batches = fetcher.streamBatches().toList();

        // then
        assertThat(batches).hasSize(1);
    }

    @Test
    void shouldNotEmitEmptyBatches() {
        // given
        LocalDateTime now = LocalDateTime.now();

        DateWindowFetcher<Item> fetcher = new DateWindowFetcher<>(
            now,
            now.plusHours(1),
            Duration.ofMinutes(30),
            10,
            (from, to, limit) -> List.of(),
            Item::time
        );

        // when
        List<List<Item>> batches = fetcher.streamBatches().toList();

        // then
        assertThat(batches).isEmpty();
    }

    @Test
    void shouldContinueFromMaxElementDate_WhenLimitIsReached() {
        // given
        LocalDateTime now = LocalDateTime.now();

        List<Item> batch1 = List.of(
            new Item(now.plusMinutes(1)),
            new Item(now.plusMinutes(5))
        );

        List<Item> batch2 = List.of(
            new Item(now.plusMinutes(6))
        );

        Deque<List<Item>> responses =
            new ArrayDeque<>(List.of(batch1, batch2));

        List<LocalDateTime> requestedFrom = new ArrayList<>();

        DateWindowFetcher<Item> fetcher = new DateWindowFetcher<>(
            now,
            now.plusHours(1),
            Duration.ofMinutes(10),
            2,
            (from, to, limit) -> {
                requestedFrom.add(from);
                return responses.isEmpty()
                    ? List.of()
                    : responses.removeFirst();
            },
            Item::time
        );

        // when
        fetcher.streamBatches().toList();

        // then
        assertThat(requestedFrom.get(1)).isEqualTo(now.plusMinutes(5));
    }

    private record Item(LocalDateTime time) {}
}
