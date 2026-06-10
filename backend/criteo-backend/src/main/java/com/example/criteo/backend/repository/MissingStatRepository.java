package com.example.criteo.backend.repository;

import com.example.criteo.backend.model.MissingStatDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MissingStatRepository extends MongoRepository<MissingStatDocument, String> {

    List<MissingStatDocument> findAllByOrderByFieldNameAsc();
}
