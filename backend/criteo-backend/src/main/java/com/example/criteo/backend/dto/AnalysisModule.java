package com.example.criteo.backend.dto;

public class AnalysisModule {

    private String key;
    private String name;
    private String endpoint;
    private String mongoCollection;
    private String status;

    public AnalysisModule() {
    }

    public AnalysisModule(String key, String name, String endpoint, String mongoCollection, String status) {
        this.key = key;
        this.name = name;
        this.endpoint = endpoint;
        this.mongoCollection = mongoCollection;
        this.status = status;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getMongoCollection() {
        return mongoCollection;
    }

    public void setMongoCollection(String mongoCollection) {
        this.mongoCollection = mongoCollection;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
