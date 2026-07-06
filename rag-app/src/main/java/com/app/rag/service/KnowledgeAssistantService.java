package com.app.rag.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

/**
 * The retrieval + generation side of RAG: on every question, looks up the
 * most relevant previously-ingested document chunks and feeds them to the
 * model as context before it answers.
 *
 * Real-world framing: an internal IT helpdesk assistant that only answers
 * from company documents (policies, runbooks, FAQs) rather than making things up.
 */
@Service
public class KnowledgeAssistantService {

    private final ChatClient chatClient;

    public KnowledgeAssistantService(OllamaChatModel chatModel, VectorStore vectorStore) {

        // Defines HOW to search the vector store: similarityThreshold filters out
        // weakly-related chunks, topK caps how many chunks come back per question.
        var documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.5)
                .topK(5)
                .build();

        // The advisor that ties retrieval into the chat flow: embeds the
        // question, fetches matching chunks via the retriever above, and
        // injects them into the prompt as context before it reaches the model.
        Advisor ragAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(documentRetriever)
                .build();

        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem("""
                        You are an internal IT helpdesk assistant.
                        Answer only using the provided context from company documents.
                        If the answer isn't in the context, say you don't know and
                        suggest the employee contact the IT helpdesk directly.
                        Keep answers concise and practical.
                        """)
                .defaultAdvisors(ragAdvisor)
                .build();
    }

    public String ask(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
