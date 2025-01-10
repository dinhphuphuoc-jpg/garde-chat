package edu.utah.uauthorbot.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.DimensionAwareEmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutionException;

@Configuration
public class PgVectorStoreConfig {
    /// alter table public.embeddings
    ///     add embedding_id uuid not null
    ///         constraint embeddings_pkey1
    ///             primary key;
    ///
    /// alter table public.embeddings
    ///     add embedding vector(384);
    ///
    /// alter table public.embeddings
    ///     add text text;
    ///
    /// alter table public.embeddings
    ///     add metadata json;

    @Value("${uauthorbot.database.host}")
    private String databaseHost;
    @Value("${uauthorbot.database.port}")
    private int databasePort;
    @Value("${uauthorbot.database.databaseName}")
    private String databaseName;
    @Value("${spring.datasource.username}")
    private String databaseUsername;
    @Value("${spring.datasource.password}")
    private String databasePassword;



    private static final String TABLE_NAME = "embeddings"; // Update to your actual table name

    private final EmbeddingModel embeddingModel;

    public PgVectorStoreConfig(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() throws ExecutionException, InterruptedException {
        // The dimensions should match the embedding model
        int dimensions = 384; // Default dimension
        if (embeddingModel instanceof DimensionAwareEmbeddingModel) {
            dimensions = ((DimensionAwareEmbeddingModel) embeddingModel).dimension();
        }

        // Create and configure the PgVector embedding store
        return PgVectorEmbeddingStore.builder()
                .host(databaseHost)
                .port(databasePort)
                .database(databaseName) // Database name
                .user(databaseUsername) // Username
                .password(databasePassword) // Password
                .table(TABLE_NAME) // Use the table you defined
                .dimension(dimensions) // Set vector dimensions
                .build();
    }

}
