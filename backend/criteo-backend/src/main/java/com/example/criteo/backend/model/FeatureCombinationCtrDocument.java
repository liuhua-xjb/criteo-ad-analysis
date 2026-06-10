package com.example.criteo.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "feature_combination_ctr")
public class FeatureCombinationCtrDocument {

    @Id
    private String id;
    private String combinationName;
    private String combinationValue;
    private Long impressions;
    private Long clicks;
    private Double ctr;
    private String rankType;
    private Double globalCtr;
    private Double exposureThreshold;
    private String generatedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getRankType() {
        return rankType;
    }

    public void setRankType(String rankType) {
        this.rankType = rankType;
    }

    public Double getGlobalCtr() {
        return globalCtr;
    }

    public void setGlobalCtr(Double globalCtr) {
        this.globalCtr = globalCtr;
    }

    public Double getExposureThreshold() {
        return exposureThreshold;
    }

    public void setExposureThreshold(Double exposureThreshold) {
        this.exposureThreshold = exposureThreshold;
    }

    public String getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(String generatedAt) {
        this.generatedAt = generatedAt;
    }
}
