package com.example.criteo.backend.repository;

import com.example.criteo.backend.model.ModelMetricsDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ModelMetricsRepository extends MongoRepository<ModelMetricsDocument, String> {

    ModelMetricsDocument findFirstByOrderByGeneratedAtDesc();
}
