package com.nitan.agenticai;

import com.nitan.agenticai.config.CampaignConfig;
import com.nitan.agenticai.nodes.CampaignNameNode;
import com.nitan.agenticai.state.CampaignState;
import com.nitan.agenticai.util.Util;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphInput;
import org.bsc.langgraph4j.RunnableConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AgenticTest {

    @Autowired
    private CampaignNameNode campaignNameNode;

    @Test
    void test() throws Exception {

        String productName = "SuperWidget";

        CompiledGraph<CampaignState> graph = new CampaignConfig().campaignGraph(campaignNameNode);

        // Generate mermaid diagram and write it to an HTML file for visualization
        Util.writeMermaidHtml(graph);

        Optional<CampaignState> result = graph.invoke(
                GraphInput.args(Map.of(
                        CampaignState.PRODUCT_NAME, productName
                )),
                RunnableConfig.empty()
        );

        assertThat(result).isPresent();

        CampaignState finalState = result.orElseThrow();

        assertThat(finalState.productName())
                .contains(productName);

        System.out.println(finalState.campaignName().get());

    }
}
