package com.infosys.hometask.service;

import com.infosys.hometask.dto.FieldDataResponse;
import com.infosys.hometask.exception.InvalidRequestException;
import com.infosys.hometask.exception.ResourceNotFoundException;
import com.infosys.hometask.model.FieldDocument;
import com.infosys.hometask.repository.FieldRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HomeTaskServiceTest {

    @Mock
    private FieldRepository fieldRepository;

    @InjectMocks
    private HomeTaskService homeTaskService;

    @Test
    void getItemsFromField_ValidFieldName_ReturnsResponses() {
        // Arrange
        String fieldName = "confirm";
        List<String> items = List.of("out=yes", "out=no");
        FieldDocument doc = new FieldDocument(null, fieldName, items);
        when(fieldRepository.findByField(fieldName)).thenReturn(Optional.of(doc));

        // Act
        FieldDataResponse response = homeTaskService.getItemsFromField(fieldName);

        // Assert
        assertEquals(items, response.responses());
        verify(fieldRepository).findByField(fieldName);
    }

    @Test
    void getItemsFromField_NonAlphanumeric_ThrowsException() {
        // Act & Assert
        InvalidRequestException ex = assertThrows(InvalidRequestException.class,
                () -> homeTaskService.getItemsFromField("confirm@123"));
        assertEquals("Field name must be alphanumeric.", ex.getMessage());
    }

    @Test
    void getItemsFromField_TooLong_ThrowsException() {
        // Arrange
        String longName = "a".repeat(101);

        // Act & Assert
        InvalidRequestException ex = assertThrows(InvalidRequestException.class,
                () -> homeTaskService.getItemsFromField(longName));
        assertEquals("Field name must not exceed 100 characters.", ex.getMessage());
    }

    @Test
    void getItemsFromField_NotFound_ThrowsException() {
        // Arrange
        String fieldName = "nonexistent";
        when(fieldRepository.findByField(fieldName)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> homeTaskService.getItemsFromField(fieldName));
        assertEquals("No items found for field name: nonexistent", ex.getMessage());
    }
}
