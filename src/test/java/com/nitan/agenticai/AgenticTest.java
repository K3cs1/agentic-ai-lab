package com.nitan.agenticai;

import com.nitan.agenticai.config.CampaignConfig;
import com.nitan.agenticai.nodes.*;
import com.nitan.agenticai.state.CampaignState;
import com.nitan.agenticai.util.CampaignStateSerializer;
import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphInput;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.checkpoint.Checkpoint;
import org.bsc.langgraph4j.checkpoint.MemorySaver;
import org.bsc.langgraph4j.checkpoint.PostgresSaverV2;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static com.nitan.agenticai.util.Util.writeMermaidHtml;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AgenticTest {

    @Autowired
    private CampaignNameNode campaignNameNode;

    @Autowired
    private AudienceNode audienceNode;

    @Autowired
    private CtaNode ctaNode;

    @Autowired
    private SocialPostNode socialPostNode;

    @Autowired
    private EmailNode emailNode;

    @Autowired
    private ArtworkPromptNode artworkPromptNode;

    @Autowired
    private ArtworkNode artworkNode;

    @Autowired
    private PublisherNode publisherNode;

    @Autowired
    private DataSource dataSource;

    private static PostgresSaverV2 postgresSaver;

    private static RunnableConfig postgresRunnableConfig;

    private static UUID threadId = UUID.fromString("7239deef-7b00-4f5f-8b5d-950048e690c6");

    @BeforeAll
    static void setUp(@Autowired DataSource dataSource) throws Exception {
        postgresSaver = PostgresSaverV2.builder()
                .datasource(dataSource)
                .stateSerializer(
                        new CampaignStateSerializer()
                )
                .createTables(true)
                .build();

        postgresRunnableConfig = RunnableConfig.builder()
                .threadId(threadId.toString())
                .addParallelNodeExecutor(
                        "artwork",
                        Executors.newFixedThreadPool(3)
                )
                .build();
    }

    @Test
    @Order(1)
    void shouldGenerateCampaignAndStoreCheckpointsInPostgres() throws Exception {
        String productName = "SuperWidget";

        CompileConfig compileConfig = CompileConfig.builder()
                .checkpointSaver(postgresSaver)
                .releaseThread(false)
                .build();

        Map<String, Object> initialState = Map.of(
                CampaignState.PRODUCT_NAME, productName,
                CampaignState.GENERATE_ARTWORK, true
        );

        CompiledGraph<CampaignState> graph = new CampaignConfig().campaignGraph(
                campaignNameNode,
                audienceNode,
                artworkPromptNode,
                artworkNode,
                ctaNode,
                socialPostNode,
                emailNode,
                publisherNode,
                compileConfig
        );

        // Generate HTML file
        writeMermaidHtml(graph);

        Optional<CampaignState> result = graph.invoke(
                GraphInput.args(initialState),
                postgresRunnableConfig
        );

        System.out.println("Thread ID: " + threadId);
        System.out.println("Graph result present: " + result.isPresent());

        Collection<Checkpoint> checkpoints =
                postgresSaver.list(postgresRunnableConfig);

        System.out.println("PostgreSQL checkpoints: " + checkpoints.size());

        checkpoints.forEach(System.out::println);

        assertThat(checkpoints).isNotEmpty();
    }

    @Test
    @Order(2)
    void shouldCopyPostgresCheckpointsToMemorySaverAndResume() throws Exception {

        // 1. Create a fresh MemorySaver
        MemorySaver memorySaver = new MemorySaver();

        // 2. Create a graph using MemorySaver
        CompileConfig memoryCompileConfig =
                CompileConfig.builder()
                        .checkpointSaver(memorySaver)
                        .releaseThread(false)
                        .build();

        CompiledGraph<CampaignState> graph = new CampaignConfig().campaignGraph(
                campaignNameNode,
                audienceNode,
                artworkPromptNode,
                artworkNode,
                ctaNode,
                socialPostNode,
                emailNode,
                publisherNode,
                memoryCompileConfig
        );

        // 3. Configurations for both savers
        RunnableConfig memoryConfig = RunnableConfig.builder()
                .threadId(threadId.toString())
                .build();

        // 4. Copy PostgreSQL checkpoints into MemorySaver
        copyCheckpointsToMemory(
                postgresRunnableConfig,
                memoryConfig,
                postgresSaver,
                memorySaver,
                "audience"
        );

        // 5. Compare histories
        var postgresHistory =
                postgresSaver.list(postgresRunnableConfig);

        var memoryHistory =
                graph.getStateHistory(memoryConfig);

        assertEquals(3, memoryHistory.size());

        System.out.println("=====================================");

        memoryHistory.forEach(snapshot -> {
            System.out.println("Node: " + snapshot.node());
            System.out.println("State: " + snapshot.state().data());
        });

        System.out.println("=====================================");

        // 4. Update the audience and resume from the copied checkpoint.
        RunnableConfig forkConfig = graph.updateState(
                memoryConfig,
                Map.of(
                        CampaignState.AUDIENCE,
                        "Startup founders interested in AI"
                ),
                "audience"
        );

        Optional<CampaignState> result = graph.invoke(
                GraphInput.resume(),
                memoryConfig
        );

        memoryHistory = graph.getStateHistory(memoryConfig);

        assertThat(memoryHistory).hasSize(10);

    }

    private void copyCheckpointsToMemory(
            RunnableConfig postgresConfig,
            RunnableConfig memoryConfig,
            PostgresSaverV2 postgresSaver,
            MemorySaver memorySaver,
            String targetNode) throws Exception {

        List<Checkpoint> checkpoints =
                new ArrayList<>(postgresSaver.list(postgresConfig));

        assertThat(checkpoints).isNotEmpty();

        int targetIndex = IntStream.range(0, checkpoints.size())
                .filter(i -> targetNode.equals(checkpoints.get(i).nodeId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Checkpoint not found: " + targetNode));

        List<Checkpoint> prefix =
                new ArrayList<>(checkpoints.subList(targetIndex, checkpoints.size()));

        Collections.reverse(prefix);

        for (Checkpoint checkpoint : prefix) {
            memorySaver.put(memoryConfig, checkpoint);
        }
    }
}
