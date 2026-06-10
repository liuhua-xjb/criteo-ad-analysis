package com.example.criteo.backend.dto;

public class FeatureCombinationCtrDto {

    private String combinationName;
    private String combinationValue;
    private long impressions;
    private long clicks;
    private double ctr;
    private String rankType;
    private double globalCtr;
    private double exposureThreshold;
    private String generatedAt;
    private boolean mock;

    public String getCombinationName() {
        return combinationName;
    }

    public void setCombinationName(String combinationName) {
        this.combinationName = combinationName;
    }

    public String getCombinationValue() {
        return combinationValue;
    }

    public void setCombinationValue(String combinationValue) {
        this.combinationValue = combinationValue;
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

    public String getRankType() {
        return rankType;
    }

    public void setRankType(String rankType) {
        this.rankType = rankType;
    }

    public double getGlobalCtr() {
        return globalCtr;
    }

    public void setGlobalCtr(double globalCtr) {
        this.globalCtr = globalCtr;
    }

    public double getExposureThreshold() {
        return exposureThreshold;
    }

    public void setExposureThreshold(double exposureThreshold) {
        this.exposureThreshold = exposureThreshold;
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
