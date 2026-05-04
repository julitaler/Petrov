package org.example.service.pricing;

import org.example.model.BuildingType;
import org.example.model.TechnicalAssignment;
import org.springframework.stereotype.Component;

/**
 * Стратегия расчёта стоимости для жилых зданий.
 * Базовая цена строительства — 50 000 руб./м², проектирование — 8% от строительства.
 */
@Component
public class ResidentialCostStrategy implements CostStrategy {

    private static final double PRICE_PER_SQM = 50_000.0;
    private static final double DESIGN_RATIO = 0.08;
    private static final double FLOOR_SURCHARGE = 0.02;

    @Override
    public BuildingType supportedType() {
        return BuildingType.RESIDENTIAL;
    }

    @Override
    public CostEstimate calculate(TechnicalAssignment tz) {
        double area = tz.getTotalArea() != null ? tz.getTotalArea() : 0;
        int floors = tz.getNumberOfFloors() != null ? tz.getNumberOfFloors() : 1;
        double floorMultiplier = 1.0 + FLOOR_SURCHARGE * Math.max(0, floors - 1);
        double construction = area * PRICE_PER_SQM * floorMultiplier;
        double design = construction * DESIGN_RATIO;
        return new CostEstimate(round(design), round(construction));
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
