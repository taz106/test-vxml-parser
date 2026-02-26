package com.infosys.hometask.service;

import com.infosys.hometask.dto.FieldDataResponse;
import com.infosys.hometask.exception.InvalidRequestException;
import com.infosys.hometask.exception.ResourceNotFoundException;
import com.infosys.hometask.model.FieldDocument;
import com.infosys.hometask.repository.FieldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HomeTaskService {

    private final FieldRepository fieldRepository;

    public FieldDataResponse getItemsFromField(String fieldName) {
        // Validation: alphanumeric, max 100 characters
        if (fieldName == null || fieldName.isBlank()) {
            throw new InvalidRequestException("Field name cannot be empty.");
        }
        if (!fieldName.matches("^[a-zA-Z0-9]+$")) {
            throw new InvalidRequestException("Field name must be alphanumeric.");
        }
        if (fieldName.length() > 100) {
            throw new InvalidRequestException("Field name must not exceed 100 characters.");
        }

        FieldDocument document = fieldRepository.findByField(fieldName)
                .orElseThrow(() -> new ResourceNotFoundException("No items found for field name: " + fieldName));

        return new FieldDataResponse(document.getItems());
    }
}
