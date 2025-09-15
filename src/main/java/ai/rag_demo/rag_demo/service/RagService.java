package ai.rag_demo.rag_demo.service;

import com.opencsv.CSVReader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
public class RagService {
//    private final ElasticsearchVectorStore vectorStore;
    @Autowired
    private final VectorStore vectorStore;

//    @Autowired
    private final ChatClient chatClient;

    RagService(VectorStore vectorStore, ChatClient.Builder clientBuilder) {
        this.vectorStore = vectorStore;
        this.chatClient = clientBuilder.build();
    }

    public void ingest(Resource path) throws IOException {
        log.info("Ingesting document from path: {}", path.getFilename());
        List<Document> docs = new ArrayList<>();
        if(Objects.requireNonNull(path.getFilename()).endsWith("csv")) {
            docs = convertCsvToDocument(path);
        } else {
            TikaDocumentReader reader = new TikaDocumentReader(path);
            docs = new TokenTextSplitter().transform(reader.read());
        }
        System.out.println("doc first line: " + docs.get(1));
        vectorStore.add(docs);
    }

    private static List<Document> convertCsvToDocument(Resource file) throws IOException {
        List<Document> documents = new ArrayList<>();
        try(CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] headers = reader.readNext();
            String[] row;
            int rowIndex = 0;

            while((row = reader.readNext()) != null) {
                StringBuilder content = new StringBuilder();
                Map<String, String> metadata = new HashMap<>();

                for(int i = 0; i < headers.length; i++) {
                    String key = headers[i].trim();
                    String value = (i < row.length) ? row[i].trim() : "";
                    content.append(key).append(": ").append(value).append(", ");
                    metadata.put(key, value);
                }
                Document doc = new Document(content.toString());
                doc.getMetadata().putAll(metadata);
                doc.getMetadata().put("row_index", String.valueOf(rowIndex++));
                documents.add(doc);
            }
            return documents;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String ragQuery(String query) {
        List<Document> vectorStoreResult = vectorStore.similaritySearch(SearchRequest.builder()
                .query(query).topK(4).similarityThreshold(0.5).build());

        log.info("Found {} results for query: {}", vectorStoreResult.size(), query);
        String documents = vectorStoreResult.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));

        if(documents.isEmpty()) {
            log.warn("No documents found for query: {}", query);
            return "No relevant documents found.";
        }

        log.info("docs found: " + documents);
        String prompt = """
                   You're assisting with providing the rules.
                   Use the information from the DOCUMENTS section to provide accurate answers to the
                   question in the QUESTION section.
                   If unsure, simply state that you don't know.
    
                   DOCUMENTS:
                   """ + documents
                   + """
                   QUESTION:
                   """ + query;
        log.info("Prompting chat client with: {}", prompt);

        String response = chatClient.
                prompt()
                .user(prompt)
                .call()
                .content();

        log.info("Response from chat client: {}", response);
        return response;
//                System.lineSeparator() +
//                "Found at page: " +
//                vectorStoreResult.getFirst().getMetadata().get(TikaDocumentReader.METADATA_SOURCE) +
//                " of the manual";
//        return "";
    }

    public String advisedRag(String query) {
        log.info("Advised RAG query: {}", query);
        String response = chatClient
                .prompt()
                .user(query)
                .advisors(new QuestionAnswerAdvisor(vectorStore))
                .call()
                .content();
        log.info("Response from chat client : {}", response);
        return response;
    }

    public String queryDateTime() {
        String response = chatClient
                .prompt("What day is day after tomorrow")
//                .tools(new DateTimeTools())
                .tools(ToolDefinition.builder().name("dateTimeQueryTool"))
                .call()
                .content();

        System.out.println(response);
        return response;
    }
}
