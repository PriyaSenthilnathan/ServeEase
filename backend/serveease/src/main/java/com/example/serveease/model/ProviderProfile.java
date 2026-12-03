
package com.example.serveease.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "provider_profiles")
public class ProviderProfile {

    @Id
    private String id;

    @Indexed(unique = true)
    private String userId;

    private String businessName;

    private String categoryId;

    private String description;

    private int experienceYears;

    private List<String> serviceAreas;

    private boolean active;

    public ProviderProfile() {
    }

    public ProviderProfile(
            String userId,
            String businessName,
            String categoryId,
            String description,
            int experienceYears,
            List<String> serviceAreas) {

        this.userId = userId;
        this.businessName = businessName;
        this.categoryId = categoryId;
        this.description = description;
        this.experienceYears = experienceYears;
        this.serviceAreas = serviceAreas;
        this.active = true;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getBusinessName() {
        return businessName;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getDescription() {
        return description;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public List<String> getServiceAreas() {
        return serviceAreas;
    }

    public boolean isActive() {
        return active;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setUserId(String userId) {
        this.userId = userId;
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

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }

    public void setServiceAreas(List<String> serviceAreas) {
        this.serviceAreas = serviceAreas;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
