package com.app.rag.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * Handles the "ETL" side of RAG: reads an uploaded document, splits it into
 * embeddable chunks, and loads those chunks into the vector store.
 *
 * This runs independently of the chat/retrieval side (KnowledgeAssistantService) -
 * you could trigger this from a file upload endpoint, a scheduled job, or a
 * message queue consumer without changing anything else.
 */
@Service
public class DocumentIngestionService {

    private static final Logger log = LoggerFactory.getLogger(DocumentIngestionService.class);

    private final VectorStore vectorStore;

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public int ingest(MultipartFile file) {
        try {
            // Step 1 - Extract: TikaDocumentReader handles PDF, DOCX, TXT, HTML, etc.
            Resource resource = new InputStreamResource(file.getInputStream()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };
            List<Document> rawDocuments = new TikaDocumentReader(resource).read();

            // Step 2 - Transform: split into token-sized chunks so each piece embeds
            // cleanly and fits comfortably within the model's context window.
            List<Document> chunks = TokenTextSplitter.builder().build().apply(rawDocuments);

            // Tag each chunk with its source filename so answers can reference it later.
            chunks.forEach(doc -> doc.getMetadata().put("source", file.getOriginalFilename()));

            // Step 3 - Load: VectorStore.add() calls the EmbeddingModel internally
            // to convert each chunk's text into a vector, then persists it.
            vectorStore.add(chunks);

            log.info("Ingested '{}' into {} chunk(s)", file.getOriginalFilename(), chunks.size());
            return chunks.size();

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read uploaded file: " + file.getOriginalFilename(), e);
        }
    }
}
