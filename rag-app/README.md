# rag-demo — IT Helpdesk Knowledge Assistant (Spring AI RAG)

A simple RAG (Retrieval-Augmented Generation) application: upload internal
documents (IT policies, FAQs, runbooks), then ask questions and get answers
grounded only in those documents.

Today it runs entirely locally with Ollama + an in-memory vector store.
It's structured so you can migrate to Postgres/pgvector later with minimal changes.

## Prerequisites

1. Install and run [Ollama](https://ollama.com) locally.
2. Pull the two models this app uses:
   ```
   ollama pull qwen2.5-coder:1.5b
   ollama pull nomic-embed-text
   ```
   (Feel free to swap `qwen2.5-coder:1.5b` for any chat model you already use —
   just update `spring.ai.ollama.chat.options.model` in `application.yml`.)

## Run it

```
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`.

## Try it

**1. Upload a document** (PDF, DOCX, TXT, etc.):

```
curl -F "file=@it-policy.pdf" http://localhost:8080/api/documents/upload
```

**2. Ask a question about it:**

```
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How do I request a new laptop?"}'
```

The in-memory vector store persists to `./data/vector-store.json` on shutdown
and reloads on startup, so you don't need to re-upload documents every restart.

## Project structure

```
src/main/java/com/app/rag/
  RagDemoApplication.java
  config/
    VectorStoreConfig.java              # in-memory SimpleVectorStore bean (delete when moving to pgvector)
    VectorStorePersistenceListener.java # saves the store to disk on shutdown (delete when moving to pgvector)
  service/
    DocumentIngestionService.java       # Extract -> Transform -> Load pipeline
    KnowledgeAssistantService.java      # retrieval + chat, via RetrievalAugmentationAdvisor
  controller/
    DocumentController.java            # POST /api/documents/upload
    AskController.java                 # POST /api/ask
  dto/
    AskRequest.java / AskResponse.java
```

## Migrating to Postgres/pgvector later

Everything is prepped, just disabled by default:

1. **pom.xml** — uncomment the `spring-ai-starter-vector-store-pgvector` and
   `postgresql` dependencies.
2. **Delete** `VectorStoreConfig.java` and `VectorStorePersistenceListener.java`
   — Spring AI auto-configures a `PgVectorStore` bean for you instead, once the
   dependency + datasource + `spring.ai.vectorstore.pgvector.*` properties are present.
3. **Start Postgres:**
   ```
   docker compose up -d postgres
   ```
4. **Run with the postgres profile:**
   ```
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
   ```

No changes needed in `DocumentIngestionService` or `KnowledgeAssistantService` —
both depend only on the `VectorStore` interface, not on which implementation backs it.

## Known limitations (intentionally simple for now)

- No authentication/authorization on the upload or ask endpoints.
- No per-user isolation — all uploaded documents are visible to every question.
- No malformed-JSON handling / retry logic on the chat side.
- Ingestion is synchronous — large files will block the upload request until fully embedded.

These are natural next steps once you're past the "does this work" stage.
