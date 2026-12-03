
package com.example.serveease.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class ProviderProfileRequest {

    @NotBlank(message = "Business name is required")
    private String businessName;

    @NotBlank(message = "Category is required")
    private String categoryId;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description is too long")
    private String description;

    @NotNull(message = "Experience is required")
    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experienceYears;

    @NotEmpty(message = "At least one service area is required")
    private List<@NotBlank String> serviceAreas;

    public String getBusinessName() {
        return businessName;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getDescription() {
        return description;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public List<String> getServiceAreas() {
        return serviceAreas;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
    }

    public void setServiceAreas(List<String> serviceAreas) {
        this.serviceAreas = serviceAreas;
    }
}
