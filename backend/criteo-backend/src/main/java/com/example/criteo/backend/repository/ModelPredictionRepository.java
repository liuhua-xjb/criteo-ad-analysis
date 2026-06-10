package com.example.criteo.backend.repository;

import com.example.criteo.backend.model.ModelPredictionDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ModelPredictionRepository extends MongoRepository<ModelPredictionDocument, String> {

    List<ModelPredictionDocument> findAllByOrderBySampleIdAsc();
}
