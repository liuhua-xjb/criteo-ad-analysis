package com.example.criteo.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "categorical_feature_top_values")
public class CategoricalFeatureTopValueDocument {

    @Id
    private String id;
    private String feature;
    private String featureValue;
    private Long impressions;
    private Long clicks;
    private Double ctr;
    private String type;
    private Double exposureThreshold;
    private Double ctrThreshold;
    private String generatedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFeature() {
        return feature;
    }

    public void setFeature(String feature) {
        this.feature = feature;
    }

    public String getFeatureValue() {
        return featureValue;
    }

    public void setFeatureValue(String featureValue) {
        this.featureValue = featureValue;
    }

    public Long getImpressions() {
        return impressions;
    }

    public void setImpressions(Long impressions) {
        this.impressions = impressions;
    }

    public Long getClicks() {
        return clicks;
    }

    public void setClicks(Long clicks) {
        this.clicks = clicks;
    }

    public Double getCtr() {
        return ctr;
    }

    public void setCtr(Double ctr) {
        this.ctr = ctr;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getExposureThreshold() {
        return exposureThreshold;
    }

    public void setExposureThreshold(Double exposureThreshold) {
        this.exposureThreshold = exposureThreshold;
    }

    public Double getCtrThreshold() {
        return ctrThreshold;
    }

    public void setCtrThreshold(Double ctrThreshold) {
        this.ctrThreshold = ctrThreshold;
    }

    public String getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(String generatedAt) {
        this.generatedAt = generatedAt;
    }
}
