package com.example.criteo.backend.dto;

public class CategoricalFeatureTopValueDto {

    private String feature;
    private String featureValue;
    private long impressions;
    private long clicks;
    private double ctr;
    private String type;
    private double exposureThreshold;
    private double ctrThreshold;
    private String generatedAt;
    private boolean mock;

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

    public long getImpressions() {
        return impressions;
    }

    public void setImpressions(long impressions) {
        this.impressions = impressions;
    }

    public long getClicks() {
        return clicks;
    }

    public void setClicks(long clicks) {
        this.clicks = clicks;
    }

    public double getCtr() {
        return ctr;
    }

    public void setCtr(double ctr) {
        this.ctr = ctr;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getExposureThreshold() {
        return exposureThreshold;
    }

    public void setExposureThreshold(double exposureThreshold) {
        this.exposureThreshold = exposureThreshold;
    }

    public double getCtrThreshold() {
        return ctrThreshold;
    }

    public void setCtrThreshold(double ctrThreshold) {
        this.ctrThreshold = ctrThreshold;
    }

    public String getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(String generatedAt) {
        this.generatedAt = generatedAt;
    }

    public boolean isMock() {
        return mock;
    }

    public void setMock(boolean mock) {
        this.mock = mock;
    }
}
