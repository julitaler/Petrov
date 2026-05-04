package org.example.service.pricing;

import org.example.model.BuildingType;
import org.example.model.TechnicalAssignment;

/**
 * Реализация шаблона GoF <b>Strategy</b>: алгоритм расчёта стоимости проектирования
 * и строительства зависит от типа здания {@link BuildingType}.
 * Конкретные стратегии выбираются {@link CostStrategyFactory}.
 */
public interface CostStrategy {

    /** Тип здания, для которого работает стратегия. */
    BuildingType supportedType();

    /** Рассчитать предварительную стоимость на основе данных ТЗ. */
    CostEstimate calculate(TechnicalAssignment tz);
}
