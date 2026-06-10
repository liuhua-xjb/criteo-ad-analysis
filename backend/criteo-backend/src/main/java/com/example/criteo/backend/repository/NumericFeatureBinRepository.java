package com.example.criteo.backend.repository;

import com.example.criteo.backend.model.NumericFeatureBinDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NumericFeatureBinRepository extends MongoRepository<NumericFeatureBinDocument, String> {

    List<NumericFeatureBinDocument> findByFeatureOrderByBinOrderAsc(String feature);
}
