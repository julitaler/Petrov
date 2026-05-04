package org.example.dto;

import jakarta.validation.constraints.*;
import org.example.model.BuildingType;

public class TzCreateDto {

    @NotBlank(message = "Название обязательно")
    private String title;

    @Size(max = 2000, message = "Описание не более 2000 символов")
    private String description;

    @NotNull(message = "Укажите количество этажей")
    @Min(value = 1, message = "Минимум 1 этаж")
    @Max(value = 200, message = "Максимум 200 этажей")
    private Integer numberOfFloors;

    @NotNull(message = "Укажите общую площадь")
    @Positive(message = "Площадь должна быть положительной")
    private Double totalArea;

    @NotNull(message = "Выберите тип здания")
    private BuildingType buildingType;

    @NotBlank(message = "Укажите адрес")
    private String address;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getNumberOfFloors() {
        return numberOfFloors;
    }

    public void setNumberOfFloors(Integer numberOfFloors) {
        this.numberOfFloors = numberOfFloors;
    }

    public Double getTotalArea() {
        return totalArea;
    }

    public void setTotalArea(Double totalArea) {
        this.totalArea = totalArea;
    }

    public BuildingType getBuildingType() {
        return buildingType;
    }

    public void setBuildingType(BuildingType buildingType) {
        this.buildingType = buildingType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
