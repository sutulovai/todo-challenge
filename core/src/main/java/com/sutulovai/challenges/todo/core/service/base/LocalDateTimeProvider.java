package com.sutulovai.challenges.todo.core.service.base;

import java.time.LocalDateTime;

@FunctionalInterface
public interface LocalDateTimeProvider {

    LocalDateTime now();
}