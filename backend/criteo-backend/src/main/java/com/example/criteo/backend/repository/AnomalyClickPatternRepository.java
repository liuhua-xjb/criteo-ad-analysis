package com.example.criteo.backend.repository;

import com.example.criteo.backend.model.AnomalyClickPatternDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AnomalyClickPatternRepository extends MongoRepository<AnomalyClickPatternDocument, String> {

    List<AnomalyClickPatternDocument> findAllByOrderByCtrDesc();
}
