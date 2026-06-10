package com.example.criteo.backend.repository;

import com.example.criteo.backend.model.ProfileSummaryDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProfileSummaryRepository extends MongoRepository<ProfileSummaryDocument, String> {

    ProfileSummaryDocument findFirstByOrderByGeneratedAtDesc();
}
