package com.example.criteo.backend.repository;

import com.example.criteo.backend.model.CategoryCardinalityDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CategoryCardinalityRepository extends MongoRepository<CategoryCardinalityDocument, String> {

    List<CategoryCardinalityDocument> findAllByOrderByDistinctCountDesc();
}
