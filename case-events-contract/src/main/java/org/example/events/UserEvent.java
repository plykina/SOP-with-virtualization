package org.example.events;

public sealed interface UserEvent {
    record Created(
            Long userId,
            String firstName,
            String lastName,
            String fullName,
            String position
    ) implements UserEvent {}

    record Updated(
            Long userId,
            String firstName,
            String lastName,
            String fullName,
            String position
    ) implements UserEvent {}

    record Deleted(
            Long userId,
            String fullName,
            int deleteCaseCount
    ) implements UserEvent {}
}
