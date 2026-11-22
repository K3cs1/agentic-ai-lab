package com.nitan.agenticai;

import com.nitan.agenticai.config.CampaignConfig;
import com.nitan.agenticai.nodes.*;
import com.nitan.agenticai.state.CampaignState;
import com.nitan.agenticai.util.Util;
import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphInput;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.checkpoint.MemorySaver;
import org.bsc.langgraph4j.state.StateSnapshot;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;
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

    @Test
    void test() throws Exception {

        String productName = "SuperWidget";


        MemorySaver memorySaver = new MemorySaver();

        CompileConfig compileConfig = CompileConfig.builder()
                .checkpointSaver(memorySaver)
                .releaseThread(false) // Keep the thread alive for the duration of the graph execution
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

        assertThat(result).isPresent();

        CampaignState finalState = result.orElseThrow();

        System.out.println("Thread ID: " + runnableConfig.threadId());

        List<StateSnapshot<CampaignState>> history = new ArrayList<>(graph.getStateHistory(runnableConfig));
        Collections.reverse(history);

        System.out.println("Graph history size: " + history.size());

        System.out.println("\n========== CHECKPOINT HISTORY ==========");

        int checkpointNumber = 1;

        for (var snapshot : history) {
            System.out.println("\n--- Checkpoint " + checkpointNumber++ + " ---");

            var state = snapshot.state();

            state.data().forEach((key, value) ->
                    System.out.println(key + " = " + value)
            );
        }

        System.out.println("\n========================================");
        System.out.println("Final state: " + finalState.data());

    }
}
