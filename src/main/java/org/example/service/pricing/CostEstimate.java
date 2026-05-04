package org.example.service.pricing;

/**
 * Предварительный расчёт стоимости проекта по {@link CostStrategy}.
 *
 * @param designCost       стоимость проектирования
 * @param constructionCost стоимость строительства
 */
public record CostEstimate(double designCost, double constructionCost) {

    public double totalCost() {
        return designCost + constructionCost;
    }
}
