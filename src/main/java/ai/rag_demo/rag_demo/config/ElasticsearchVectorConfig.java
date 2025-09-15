package ai.rag_demo.rag_demo.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.ai.vectorstore.elasticsearch.autoconfigure.ElasticsearchVectorStoreAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//@Configuration
public class ElasticsearchVectorConfig {

    @Bean
    public ElasticsearchVectorStore elasticsearchVectorStore(EmbeddingModel embeddingModel ) {
         ElasticsearchVectorStoreAutoConfiguration esVectorConfig = new ElasticsearchVectorStoreAutoConfiguration();
//         esVectorConfig.
        return null;
    }
}
