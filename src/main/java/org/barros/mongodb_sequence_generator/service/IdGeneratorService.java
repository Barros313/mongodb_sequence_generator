package org.barros.mongodb_sequence_generator.service;

import org.barros.mongodb_sequence_generator.model.DatabaseSequence;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.time.Instant;

public class IdGeneratorService {

    private final MongoOperations mongoOperations;

    public IdGeneratorService(MongoOperations mongoOperations) {
        this.mongoOperations = mongoOperations;
    }

    public String generateId(String entityName) {
        long timestamp = Instant.now().toEpochMilli();

        return getSequenceFromDatabase(entityName) + "-" + timestamp;
    }

    private long getSequenceFromDatabase(String entityName) {
        Query query = new Query(
                Criteria.where("_id").is(entityName)
        );

        Update update = new Update()
                .inc("sequence", 1);

        FindAndModifyOptions options =
                FindAndModifyOptions.options()
                        .returnNew(true)
                        .upsert(true);

        DatabaseSequence sequence = mongoOperations.findAndModify(
                query,
                update,
                options,
                DatabaseSequence.class
        );

        if (sequence == null) {
            throw new IllegalStateException(
                    "Failed to generate ID for " + entityName
            );
        }

        return sequence.getSequence();
    }
}
