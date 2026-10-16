package com.example.ordermanagement.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public KnowledgeBaseService(
            VectorStore vectorStore,
            ChatClient.Builder chatClientBuilder) {

        this.vectorStore = vectorStore;
        this.chatClient = chatClientBuilder.build();
    }

    public int loadKnowledgeDocuments() throws IOException {

        Resource[] resources =
                new PathMatchingResourcePatternResolver()
                        .getResources("classpath:/knowledge/*.md");

        List<Document> documents = new ArrayList<>();

        for (Resource resource : resources) {

            TextReader reader = new TextReader(resource);

            reader.getCustomMetadata().put(
                    "source",
                    resource.getFilename()
            );

            documents.addAll(reader.get());
        }

        if (documents.isEmpty()) {
            return 0;
        }

        vectorStore.add(documents);

        return documents.size();
    }

    public List<Document> searchKnowledge(String question) {

        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .build()
        );
    }

    public String answerQuestion(String question) {

        List<Document> documents = searchKnowledge(question);

        if (documents.isEmpty()) {
            return "I could not find relevant information in the knowledge base.";
        }

        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        return chatClient.prompt()
                .system("""
                        You are a helpful customer support assistant.

                        Answer the user's question using only the
                        information provided in the context.

                        If the context does not contain the answer,
                        clearly say that you do not have enough
                        information to answer.

                        Do not invent policies, prices, or facts.
                        """)
                .user("""
                        Context:
                        %s

                        Question:
                        %s
                        """.formatted(context, question))
                .call()
                .content();
    }
}
