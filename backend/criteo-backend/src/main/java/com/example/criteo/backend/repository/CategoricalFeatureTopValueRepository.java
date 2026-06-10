package com.example.criteo.backend.repository;

import com.example.criteo.backend.model.CategoricalFeatureTopValueDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CategoricalFeatureTopValueRepository extends MongoRepository<CategoricalFeatureTopValueDocument, String> {

    List<CategoricalFeatureTopValueDocument> findByFeatureOrderByImpressionsDesc(String feature);
}
