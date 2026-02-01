package com.sutulovai.challenges.todo.core.repository.jooq;

import com.sutulovai.challenges.todo.core.repository.TodoItemRepository;
import com.sutulovai.challenges.todo.core.repository.jooq.mapper.TodoItemMapper;
import com.sutulovai.challenges.todo.jooq.tables.records.TodoItemRecord;
import com.sutulovai.challenges.todo.model.domain.TodoItem;
import com.sutulovai.challenges.todo.model.domain.TodoStatus;
import com.sutulovai.challenges.todo.model.exception.ConflictException;
import org.jooq.DSLContext;
import org.jooq.Record1;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.sutulovai.challenges.todo.jooq.tables.TodoItem.TODO_ITEM;
import static org.jooq.impl.DSL.min;

@Repository
public class JooqTodoItemRepository implements TodoItemRepository {

    private static final int MAX_LIMIT = 200;

    private final DSLContext dsl;

    public JooqTodoItemRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Optional<LocalDateTime> findEarliestCreatedAt() {
        return dsl
            .select(min(TODO_ITEM.CREATED_AT))
            .from(TODO_ITEM)
            .fetchOptional(Record1::value1);
    }

    @Override
    public Optional<LocalDateTime> findEarliestNotDoneDueDate() {
        return dsl
            .select(min(TODO_ITEM.DUE_DATE))
            .from(TODO_ITEM)
            .where(TODO_ITEM.STATUS.eq(TodoStatus.NOT_DONE.name()))
            .and(TODO_ITEM.DUE_DATE.isNotNull())
            .fetchOptional(Record1::value1);
    }

    @Override
    public Optional<TodoItem> findById(UUID id) {
        return dsl.selectFrom(TODO_ITEM)
            .where(TODO_ITEM.ID.eq(id))
            .fetchOptional(TodoItemMapper::toDomain);
    }

    @Override
    public List<TodoItem> findAllBetween(LocalDateTime from, LocalDateTime to, int limit) {
        int effectiveLimit = Math.min(limit, MAX_LIMIT);

        return dsl.selectFrom(TODO_ITEM)
            .where(TODO_ITEM.CREATED_AT.ge(from))
            .and(TODO_ITEM.CREATED_AT.lt(to))
            .orderBy(TODO_ITEM.CREATED_AT.asc())
            .limit(effectiveLimit)
            .fetch(TodoItemMapper::toDomain);
    }

    @Override
    public List<TodoItem> findActiveBetween(
        LocalDateTime from,
        LocalDateTime to,
        int limit
    ) {
        int effectiveLimit = Math.min(limit, MAX_LIMIT);

        return dsl.selectFrom(TODO_ITEM)
            .where(TODO_ITEM.STATUS.eq(TodoStatus.NOT_DONE.name()))
            .and(TODO_ITEM.CREATED_AT.ge(from))
            .and(TODO_ITEM.CREATED_AT.lt(to))
            .orderBy(TODO_ITEM.CREATED_AT.asc())
            .limit(effectiveLimit)
            .fetch(TodoItemMapper::toDomain);
    }

    @Override
    public List<TodoItem> findNotDoneWithDueDateBetween(LocalDateTime from, LocalDateTime to, int limit) {
        return dsl.selectFrom(TODO_ITEM)
            .where(TODO_ITEM.STATUS.eq(TodoStatus.NOT_DONE.name()))
            .and(TODO_ITEM.DUE_DATE.isNotNull())
            .and(TODO_ITEM.DUE_DATE.ge(from))
            .and(TODO_ITEM.DUE_DATE.lt(to))
            .orderBy(TODO_ITEM.DUE_DATE.asc())
            .limit(limit)
            .fetch(TodoItemMapper::toDomain);
    }

    @Override
    public TodoItem save(TodoItem item) {
        TodoItemRecord existing = fetchRecord(item.id);

        if (existing == null) {
            insert(item);
            return item;
        }

        if (isSameVersion(existing, item)) {
            return item;
        }

        updateWithOptimisticLock(item);
        return item;
    }

    private TodoItemRecord fetchRecord(UUID id) {
        return dsl.fetchOne(TODO_ITEM, TODO_ITEM.ID.eq(id));
    }

    private void insert(TodoItem item) {
        TodoItemRecord record = dsl.newRecord(TODO_ITEM);
        TodoItemMapper.toRecord(item, record);
        record.store();
    }

    private boolean isSameVersion(TodoItemRecord record, TodoItem item) {
        return record.getVersion().equals(item.version);
    }

    private void updateWithOptimisticLock(TodoItem item) {
        int updated = dsl.update(TODO_ITEM)
            .set(TODO_ITEM.DESCRIPTION, item.description)
            .set(TODO_ITEM.STATUS, item.status.name())
            .set(TODO_ITEM.DUE_DATE, item.dueDate)
            .set(TODO_ITEM.DONE_AT, item.doneAt)
            .set(TODO_ITEM.VERSION, item.version)
            .where(TODO_ITEM.ID.eq(item.id))
            .and(TODO_ITEM.VERSION.eq(item.version - 1))
            .execute();

        if (updated == 0) {
            throw new ConflictException("Optimistic lock failed for todo " + item.id);
        }
    }
}
