package org.barros.mongodb_sequence_generator.service;

import org.barros.mongodb_sequence_generator.model.DatabaseSequence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdGeneratorServiceTest {

    @Mock
    private MongoOperations mongoOperations;

    @InjectMocks
    private IdGeneratorService idGeneratorService;

    private DatabaseSequence sequence;

    @BeforeEach
    void setUp() {
        sequence = new DatabaseSequence();
        sequence.setId("product");
        sequence.setSequence(1L);
    }

    @Test
    void shouldGenerateIdSuccessfully() {

        when(mongoOperations.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DatabaseSequence.class)
        )).thenReturn(sequence);

        String id = idGeneratorService.generateId("product");

        assertNotNull(id);
        assertTrue(id.matches("1-\\d{13}"));
    }

    @Test
    void shouldCallMongoDBToIncrementSequence() {

        when(mongoOperations.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DatabaseSequence.class)
        )).thenReturn(sequence);

        idGeneratorService.generateId("product");

        verify(mongoOperations, times(1))
                .findAndModify(
                        any(Query.class),
                        any(Update.class),
                        any(FindAndModifyOptions.class),
                        eq(DatabaseSequence.class)
                );
    }

    @Test
    void shouldThrowExceptionWhenSequenceIsNull() {

        when(mongoOperations.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DatabaseSequence.class)
        )).thenReturn(null);

        assertThrows(
                IllegalStateException.class,
                () -> idGeneratorService.generateId("product")
        );
    }

    @Test
    void shouldGenerateIdsForDifferentEntities() {
        DatabaseSequence customerSequence = new DatabaseSequence();
        customerSequence.setId("customer");
        customerSequence.setSequence(10L);

        when(mongoOperations.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DatabaseSequence.class)
        )).thenReturn(sequence, customerSequence);

        String productId = idGeneratorService.generateId("product");
        String customerId = idGeneratorService.generateId("customer");

        assertTrue(productId.startsWith("1-"));
        assertTrue(customerId.startsWith("10-"));
        assertNotEquals(productId, customerId);
    }
}