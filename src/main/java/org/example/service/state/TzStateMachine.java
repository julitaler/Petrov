package org.example.service.state;

import org.example.model.TzStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Реализация шаблона GoF <b>State</b> для жизненного цикла технического задания.
 * <p>
 * Хранит таблицу допустимых переходов между статусами {@link TzStatus} и
 * проверяет, можно ли совершить переход. Любой переход вне таблицы трактуется
 * как нарушение бизнес-правил и приводит к {@link IllegalStateException}.
 */
@Component
public class TzStateMachine {

    private final Map<TzStatus, Set<TzStatus>> allowed = new EnumMap<>(TzStatus.class);

    public TzStateMachine() {
        allowed.put(TzStatus.NEW, EnumSet.of(TzStatus.REGISTERED, TzStatus.REJECTED));
        allowed.put(TzStatus.REGISTERED, EnumSet.of(TzStatus.IN_PROGRESS, TzStatus.REJECTED));
        allowed.put(TzStatus.IN_PROGRESS, EnumSet.of(TzStatus.COMPLETED));
        allowed.put(TzStatus.COMPLETED, EnumSet.noneOf(TzStatus.class));
        allowed.put(TzStatus.REJECTED, EnumSet.noneOf(TzStatus.class));
    }

    /**
     * Проверяет, разрешён ли переход {@code from -> to}.
     *
     * @throws IllegalStateException если переход недопустим
     */
    public void validate(TzStatus from, TzStatus to) {
        Set<TzStatus> next = allowed.getOrDefault(from, EnumSet.noneOf(TzStatus.class));
        if (!next.contains(to)) {
            throw new IllegalStateException(
                    "Недопустимый переход статуса ТЗ: " + from + " -> " + to);
        }
    }
}
