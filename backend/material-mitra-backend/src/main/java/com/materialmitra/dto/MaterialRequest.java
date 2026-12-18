package com.materialmitra.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class MaterialRequest {

    @NotBlank(message = "Material name is required")
    @Size(max = 120, message = "Name must be 120 characters or less")
    private String name;

    @Size(max = 1000, message = "Description must be 1000 characters or less")
    private String description;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Type is required")
    @Pattern(regexp = "(?i)SELL|DONATE", message = "Type must be SELL or DONATE")
    private String type;

    private Double price;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be positive")
    private Integer quantity;

    @NotBlank(message = "Unit is required")
    @Size(max = 30, message = "Unit must be 30 characters or less")
    private String unit;

    @NotBlank(message = "Condition grade is required")
    private String condition;

    @Size(max = 300, message = "Composition must be 300 characters or less")
    private String composition;

    @Size(max = 120, message = "Dimensions must be 120 characters or less")
    private String dimensions;

    @Size(max = 120, message = "Pickup window must be 120 characters or less")
    private String pickupWindow;

    @Size(max = 200, message = "Location must be 200 characters or less")
    private String location;

    @Size(max = 1000, message = "Image URL must be 1000 characters or less")
    private String imageUrl;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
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

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getComposition() {
        return composition;
    }

    public void setComposition(String composition) {
        this.composition = composition;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public String getPickupWindow() {
        return pickupWindow;
    }

    public void setPickupWindow(String pickupWindow) {
        this.pickupWindow = pickupWindow;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
