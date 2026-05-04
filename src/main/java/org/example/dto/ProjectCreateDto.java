package org.example.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ProjectCreateDto {

    @NotNull
    private Long tzId;

    private Long leadConstructorId;

    @NotNull(message = "Укажите стоимость проектирования")
    @Positive(message = "Стоимость должна быть положительной")
    private Double designCost;

    @NotNull(message = "Укажите стоимость строительства")
    @Positive(message = "Стоимость должна быть положительной")
    private Double constructionCost;

    public Long getTzId() {
        return tzId;
    }

    public void setTzId(Long tzId) {
        this.tzId = tzId;
    }

    public Long getLeadConstructorId() {
        return leadConstructorId;
    }

    public void setLeadConstructorId(Long leadConstructorId) {
        this.leadConstructorId = leadConstructorId;
    }

    public Double getDesignCost() {
        return designCost;
    }

    public void setDesignCost(Double designCost) {
        this.designCost = designCost;
    }

    public Double getConstructionCost() {
        return constructionCost;
    }

    public void setConstructionCost(Double constructionCost) {
        this.constructionCost = constructionCost;
    }
}
