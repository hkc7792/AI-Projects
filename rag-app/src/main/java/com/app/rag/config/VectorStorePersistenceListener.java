package com.app.rag.config;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * Saves the in-memory SimpleVectorStore to disk on application shutdown,
 * so previously-ingested documents aren't lost every time the app restarts.
 *
 * DELETE THIS CLASS along with VectorStoreConfig when you migrate to pgvector -
 * a real database persists automatically, no manual save/load needed.
 */
@Component
public class VectorStorePersistenceListener {

    private static final Logger log = LoggerFactory.getLogger(VectorStorePersistenceListener.class);

    private final SimpleVectorStore vectorStore;
    private final String persistencePath;

    public VectorStorePersistenceListener(
            VectorStore vectorStore,
            @Value("${app.vector-store.persistence-path:./data/vector-store.json}") String persistencePath) {
        // Safe cast: this app only ever wires SimpleVectorStore as the VectorStore bean today.
        this.vectorStore = (SimpleVectorStore) vectorStore;
        this.persistencePath = persistencePath;
    }

    @PreDestroy
    public void saveOnShutdown() {
        File file = new File(persistencePath);
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        log.info("Persisting vector store to {}", file.getAbsolutePath());
        // before VectorStorePersistenceListener bean will destroy - store the file in vector store
        vectorStore.save(file);
    }
}
