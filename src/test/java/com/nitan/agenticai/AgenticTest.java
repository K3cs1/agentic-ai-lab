package com.nitan.agenticai;

import com.nitan.agenticai.config.CampaignConfig;
import com.nitan.agenticai.config.ContentGenerationSubgraph;
import com.nitan.agenticai.nodes.*;
import com.nitan.agenticai.state.CampaignState;
import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphInput;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.checkpoint.PostgresSaverV2;
import org.bsc.langgraph4j.serializer.std.ObjectStreamStateSerializer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.util.Map;
import java.util.Optional;

import static com.nitan.agenticai.util.Util.writeMermaidHtml;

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
    private HumanReviewNode humanReviewNode;

    @Autowired
    private PublisherNode publisherNode;

    @Autowired
    private DataSource dataSource;


    private static PostgresSaverV2 postgresSaver;

    private static RunnableConfig runnableConfig;

    @BeforeAll
    static void setUp(@Autowired DataSource dataSource) throws Exception {
        postgresSaver = PostgresSaverV2.builder()
                .datasource(dataSource)
                .stateSerializer(
                        new ObjectStreamStateSerializer<>(
                                CampaignState::new
                        )
                )
                .createTables(true)
                .build();

        runnableConfig = RunnableConfig.builder()
                .build();
    }

    @Test
    @Order(0)
    void generateDiagram() {

        CampaignConfig campaignGraphConfig = new CampaignConfig();

        try {
            CompiledGraph<CampaignState> graph =
                    campaignGraphConfig.campaignGraph(
                            campaignNameNode,
                            audienceNode,
                            artworkPromptNode,
                            artworkNode,
                            ctaNode,
                            socialPostNode,
                            emailNode,
                            humanReviewNode,
                            publisherNode,
                            CompileConfig.builder()
                                    .checkpointSaver(postgresSaver)
                                    .releaseThread(false)
                                    .interruptBefore("humanReview")
                                    .build()
                    );

            // Generate HTML file
            writeMermaidHtml(graph);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @Order(1)
    void shouldGenerateCampaignAndStoreCheckpointsInPostgres() throws Exception {

        String productName = "SuperWidget";

        Map<String, Object> initialState = Map.of(
                CampaignState.PRODUCT_NAME, productName,
                CampaignState.GENERATE_ARTWORK, true
        );

        CampaignConfig campaignGraphConfig = new CampaignConfig();

        CompiledGraph<CampaignState> graph =
                campaignGraphConfig.campaignGraph(
                        campaignNameNode,
                        audienceNode,
                        artworkPromptNode,
                        artworkNode,
                        ctaNode,
                        socialPostNode,
                        emailNode,
                        humanReviewNode,
                        publisherNode,
                        CompileConfig.builder()
                                .checkpointSaver(postgresSaver)
                                .releaseThread(false)
                                .interruptBefore("humanReview")
                                .build()
                );

        // Generate HTML file
        writeMermaidHtml(graph);


        RunnableConfig config =
                ContentGenerationSubgraph.configure(
                        runnableConfig
                );

        Optional<CampaignState> result = graph.invoke(
                GraphInput.args(initialState),
                config
        );
    }

    @Test
    @Order(2)
    void shouldResumeFromHumanReview() throws Exception {

        CampaignConfig campaignGraphConfig = new CampaignConfig();

        CompiledGraph<CampaignState> graph =
                campaignGraphConfig.campaignGraph(
                        campaignNameNode,
                        audienceNode,
                        artworkPromptNode,
                        artworkNode,
                        ctaNode,
                        socialPostNode,
                        emailNode,
                        humanReviewNode,
                        publisherNode,
                        CompileConfig.builder()
                                .checkpointSaver(postgresSaver)
                                .releaseThread(false)
                                .interruptBefore("humanReview")
                                .build()
                );

        RunnableConfig reviewConfig = graph.updateState(
                runnableConfig,
                Map.of(
                        CampaignState.REVIEW_DECISION,
                        CampaignState.APPROVE
                ),
                "humanReview"
        );

        graph.invoke(GraphInput.resume(), reviewConfig);
    }
}
