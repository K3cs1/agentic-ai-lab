package com.nitan.agenticai;

import com.nitan.agenticai.config.CampaignConfig;
import com.nitan.agenticai.nodes.*;
import com.nitan.agenticai.state.CampaignState;
import com.nitan.agenticai.util.CampaignStateSerializer;
import com.nitan.agenticai.util.Util;
import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphInput;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.checkpoint.PostgresSaverV2;
import org.bsc.langgraph4j.state.StateSnapshot;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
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

    @Test
    void test() throws Exception {

        String productName = "SuperWidget";


        PostgresSaverV2 memorySaver = PostgresSaverV2.builder()
                .datasource(dataSource)
                .stateSerializer(
                        new CampaignStateSerializer()
                )
                .createTables(true)
                .build();

        CompileConfig compileConfig = CompileConfig.builder()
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
                compileConfig
        );

        RunnableConfig runnableConfig = RunnableConfig.builder()
                .addParallelNodeExecutor(
                        "artwork",
                        Executors.newFixedThreadPool(3)
                )
                .build();

        // Generate mermaid diagram and write it to an HTML file for visualization
        Util.writeMermaidHtml(graph);

        Optional<CampaignState> result = graph.invoke(
                GraphInput.args(Map.of(
                        CampaignState.PRODUCT_NAME, productName,
                        CampaignState.GENERATE_ARTWORK, false
                )),
                runnableConfig
        );


        Collection<StateSnapshot<CampaignState>> history = graph.getStateHistory(runnableConfig);
        System.out.println("History snapshots: " + history.size());

        StateSnapshot<CampaignState> checkpoint = history.stream()
                .filter(snapshot -> "audience".equals(snapshot.nextNodeId()))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Checkpoint before AudienceNode not found"
                        )
                );

        //Fork: change audience as if AudienceNode produced it
        RunnableConfig forkConfig = graph.updateState(
                checkpoint.config(runnableConfig),
                Map.of(
                        CampaignState.AUDIENCE,
                        "Startup founders"
                ),
                "audience"
        );

        //Resume from the fork
        Optional<CampaignState> forkedResult = graph.invoke(
                GraphInput.resume(),
                forkConfig
        );

        CampaignState finalState = forkedResult.orElseThrow();

        //Verify updated state
        assertThat(finalState.audience()).contains("Startup founders");

        System.out.println("\nForked final state:");
        System.out.println(finalState.data());

        //Inspect history again
        history = graph.getStateHistory(runnableConfig);

        System.out.println("\n========== UPDATED HISTORY ==========");
        System.out.println("History snapshots: " + history.size());

        history.forEach(snapshot ->
                System.out.println(snapshot)
        );

        System.out.println("\n========== END OF UPDATED HISTORY ==========");


    }
}
