package com.app.rag.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

/**
 * Defines the VectorStore bean backed by Spring AI's SimpleVectorStore
 * (in-memory, backed by a Map internally) so we can get a working RAG
 * pipeline running today without standing up a database.
 *
 * MIGRATION NOTE: when you switch to pgvector later (see application-postgres.yml
 * and docker-compose.yml), Spring AI's pgvector starter auto-configures its own
 * VectorStore bean automatically based on the datasource + spring.ai.vectorstore.pgvector.*
 * properties. At that point, DELETE this whole class (and VectorStorePersistenceListener)
 * so it doesn't conflict with the auto-configured bean.
 */
@Configuration
public class VectorStoreConfig {

    private static final Logger log = LoggerFactory.getLogger(VectorStoreConfig.class);

    @Bean
    public VectorStore vectorStore(
            EmbeddingModel embeddingModel,
            @Value("${app.vector-store.persistence-path:./data/vector-store.json}") String persistencePath) {

        SimpleVectorStore store = SimpleVectorStore.builder(embeddingModel).build();

        File file = new File(persistencePath);
        if (file.exists()) {
            log.info("Loading existing vector store from {}", file.getAbsolutePath());
            store.load(file);
        } else {
            log.info("No existing vector store found at {} - starting with an empty knowledge base", file.getAbsolutePath());
        }

        return store;
    }
}
