package com.example.criteo.backend.dto;

public class ProfileSummaryDto {

    private long totalSamples;
    private long clickSamples;
    private long nonClickSamples;
    private double overallCtr;
    private double positiveRatio;
    private double negativeRatio;
    private double negativePositiveRatio;
    private String sourcePath;
    private String generatedAt;
    private boolean mock;

    public long getTotalSamples() {
        return totalSamples;
    }

    public void setTotalSamples(long totalSamples) {
        this.totalSamples = totalSamples;
    }

    public long getClickSamples() {
        return clickSamples;
    }

    public void setClickSamples(long clickSamples) {
        this.clickSamples = clickSamples;
    }

    public long getNonClickSamples() {
        return nonClickSamples;
    }

    public void setNonClickSamples(long nonClickSamples) {
        this.nonClickSamples = nonClickSamples;
    }

    public double getOverallCtr() {
        return overallCtr;
    }

    public void setOverallCtr(double overallCtr) {
        this.overallCtr = overallCtr;
    }

    public double getPositiveRatio() {
        return positiveRatio;
    }

    public void setPositiveRatio(double positiveRatio) {
        this.positiveRatio = positiveRatio;
    }

    public double getNegativeRatio() {
        return negativeRatio;
    }

    public void setNegativeRatio(double negativeRatio) {
        this.negativeRatio = negativeRatio;
    }

    public double getNegativePositiveRatio() {
        return negativePositiveRatio;
    }

    public void setNegativePositiveRatio(double negativePositiveRatio) {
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

    public boolean isMock() {
        return mock;
    }

    public void setMock(boolean mock) {
        this.mock = mock;
    }
}
