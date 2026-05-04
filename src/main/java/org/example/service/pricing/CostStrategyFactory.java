package org.example.service.pricing;

import org.example.model.BuildingType;
import org.example.model.TechnicalAssignment;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Реализация шаблона GoF <b>Factory Method</b>: подбирает подходящую {@link CostStrategy}
 * по {@link BuildingType}. Стратегии собираются Spring'ом в общий список и
 * индексируются по типу здания.
 */
@Component
public class CostStrategyFactory {

    private final Map<BuildingType, CostStrategy> registry = new EnumMap<>(BuildingType.class);

    public CostStrategyFactory(List<CostStrategy> strategies) {
        for (CostStrategy s : strategies) {
            registry.put(s.supportedType(), s);
        }
    }

    /**
     * Возвращает стратегию для заданного типа здания.
     *
     * @throws IllegalArgumentException если тип здания не поддерживается
     */
    public CostStrategy forType(BuildingType type) {
        CostStrategy s = registry.get(type);
        if (s == null) {
            throw new IllegalArgumentException("Стратегия расчёта не найдена для типа: " + type);
        }
        return s;
    }

    /** Удобный шорткат: рассчитать стоимость прямо по ТЗ. */
    public CostEstimate estimate(TechnicalAssignment tz) {
        return forType(tz.getBuildingType()).calculate(tz);
    }
}
