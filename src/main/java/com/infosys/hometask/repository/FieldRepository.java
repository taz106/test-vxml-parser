package com.infosys.hometask.repository;

import com.infosys.hometask.model.FieldDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FieldRepository extends MongoRepository<FieldDocument, String> {
    Optional<FieldDocument> findByField(String field);
}
