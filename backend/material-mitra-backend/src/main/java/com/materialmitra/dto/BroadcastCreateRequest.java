package com.materialmitra.dto;

import java.util.List;

import jakarta.validation.constraints.Size;

public class BroadcastCreateRequest {

    @Size(max = 120, message = "Material name must be 120 characters or less")
    private String materialName;

    private String category;

    private Integer quantity;

    @Size(max = 30, message = "Unit must be 30 characters or less")
    private String unit;

    private String conditionGrade;

    @Size(max = 200, message = "Location must be 200 characters or less")
    private String location;

    @Size(max = 200, message = "Area filter must be 200 characters or less")
    private String areaFilter;

    private String neededBy;

    @Size(max = 1000, message = "Note must be 1000 characters or less")
    private String note;

    private List<Long> supplierIds;

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getConditionGrade() {
        return conditionGrade;
    }

    public void setConditionGrade(String conditionGrade) {
        this.conditionGrade = conditionGrade;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getAreaFilter() {
        return areaFilter;
    }

    public void setAreaFilter(String areaFilter) {
        this.areaFilter = areaFilter;
    }

    public String getNeededBy() {
        return neededBy;
    }

    public void setNeededBy(String neededBy) {
        this.neededBy = neededBy;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public List<Long> getSupplierIds() {
        return supplierIds;
    }

    public void setSupplierIds(List<Long> supplierIds) {
        this.supplierIds = supplierIds;
    }
}
