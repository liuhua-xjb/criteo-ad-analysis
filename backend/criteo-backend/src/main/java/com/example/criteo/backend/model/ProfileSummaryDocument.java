package com.example.criteo.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "profile_summary")
public class ProfileSummaryDocument {

    @Id
    private String id;
    private Long totalSamples;
    private Long clickSamples;
    private Long nonClickSamples;
    private Double overallCtr;
    private Double positiveRatio;
    private Double negativeRatio;
    private Double negativePositiveRatio;
    private String sourcePath;
    private String generatedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getTotalSamples() {
        return totalSamples;
    }

    public void setTotalSamples(Long totalSamples) {
        this.totalSamples = totalSamples;
    }

    public Long getClickSamples() {
        return clickSamples;
    }

    public void setClickSamples(Long clickSamples) {
        this.clickSamples = clickSamples;
    }

    public Long getNonClickSamples() {
        return nonClickSamples;
    }

    public void setNonClickSamples(Long nonClickSamples) {
        this.nonClickSamples = nonClickSamples;
    }

    public Double getOverallCtr() {
        return overallCtr;
    }

    public void setOverallCtr(Double overallCtr) {
        this.overallCtr = overallCtr;
    }

    public Double getPositiveRatio() {
        return positiveRatio;
    }

    public void setPositiveRatio(Double positiveRatio) {
        this.positiveRatio = positiveRatio;
    }

    public Double getNegativeRatio() {
        return negativeRatio;
    }

    public void setNegativeRatio(Double negativeRatio) {
        this.negativeRatio = negativeRatio;
    }

    public Double getNegativePositiveRatio() {
        return negativePositiveRatio;
    }

    public void setNegativePositiveRatio(Double negativePositiveRatio) {
        this.negativePositiveRatio = negativePositiveRatio;
    }

    public String getSourcePath() {
        return sourcePath;
    }

    public void setSourcePath(String sourcePath) {
        this.sourcePath = sourcePath;
    }

    public String getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(String generatedAt) {
        this.generatedAt = generatedAt;
    }
}
