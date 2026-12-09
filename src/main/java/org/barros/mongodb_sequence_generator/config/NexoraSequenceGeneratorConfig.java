package org.barros.mongodb_sequence_generator.config;

import org.barros.mongodb_sequence_generator.service.IdGeneratorService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.MongoOperations;

@AutoConfiguration
public class NexoraSequenceGeneratorConfig {

    @Bean
    @ConditionalOnBean(MongoOperations.class)
    @ConditionalOnMissingBean(IdGeneratorService.class)
    public IdGeneratorService GeneratorService(MongoOperations mongoOperations) {
        return new IdGeneratorService(mongoOperations);
    }
}
