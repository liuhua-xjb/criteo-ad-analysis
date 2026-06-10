package com.example.criteo.backend.dto;

public class ModelMetricsDto {

    private String algorithm;
    private double accuracy;
    private double auc;
    private double precision;
    private double recall;
    private double f1;
    private long trainCount;
    private long testCount;
    private long maxRows;
    private String featureColumns;
    private String generatedAt;
    private boolean mock;

    public String getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(double accuracy) {
        this.accuracy = accuracy;
    }

    public double getAuc() {
        return auc;
    }

    public void setAuc(double auc) {
        this.auc = auc;
    }

    public double getPrecision() {
        return precision;
    }

    public void setPrecision(double precision) {
        this.precision = precision;
    }

    public double getRecall() {
        return recall;
    }

    public void setRecall(double recall) {
        this.recall = recall;
    }

    public double getF1() {
        return f1;
    }

    public void setF1(double f1) {
        this.f1 = f1;
    }

    public long getTrainCount() {
        return trainCount;
    }

    public void setTrainCount(long trainCount) {
        this.trainCount = trainCount;
    }

    public long getTestCount() {
        return testCount;
    }

    public void setTestCount(long testCount) {
        this.testCount = testCount;
    }

    public long getMaxRows() {
        return maxRows;
    }

    public void setMaxRows(long maxRows) {
        this.maxRows = maxRows;
    }

    public String getFeatureColumns() {
        return featureColumns;
    }

    public void setFeatureColumns(String featureColumns) {
        this.featureColumns = featureColumns;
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
