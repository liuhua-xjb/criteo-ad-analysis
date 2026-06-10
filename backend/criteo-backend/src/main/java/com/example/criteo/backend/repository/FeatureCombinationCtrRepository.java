package com.example.criteo.backend.repository;

import com.example.criteo.backend.model.FeatureCombinationCtrDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FeatureCombinationCtrRepository extends MongoRepository<FeatureCombinationCtrDocument, String> {

    List<FeatureCombinationCtrDocument> findAllByOrderByCtrDesc();
}
