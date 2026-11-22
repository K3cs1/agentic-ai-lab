package com.nitan.agenticai.config;

import com.nitan.agenticai.nodes.*;
import com.nitan.agenticai.state.CampaignState;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.StateGraph;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

@Configuration
public class CampaignConfig {

    @Bean
    public CompiledGraph<CampaignState> campaignGraph(
            CampaignNameNode campaignNameNode,
            AudienceNode audienceNode,
            ArtworkPromptNode artworkPromptNode,
            ArtworkNode artworkNode,
            CtaNode ctaNode,
            SocialPostNode socialPostNode,
            EmailNode emailNode,
            PublisherNode publisherNode
    ) throws Exception {

        return new StateGraph<>(CampaignState::new)

                // Register nodes
                .addNode("campaignName", node_async(campaignNameNode::execute))
                .addNode("audience", node_async(audienceNode::execute))
                .addNode("artworkPrompt", node_async(artworkPromptNode::execute))
                .addNode("artwork", node_async(artworkNode::execute))
                .addNode("cta", node_async(ctaNode::execute))
                .addNode("socialPost", node_async(socialPostNode::execute))
                .addNode("email", node_async(emailNode::execute))
                .addNode("publish", node_async(publisherNode::execute))
                .addNode("forkPoint", node_async(state -> Map.of()))
                .addNode("joinPoint", node_async(state -> Map.of())) // Define the join point

                // Connect nodes serially
                .addEdge(START, "campaignName")
                .addEdge("campaignName", "audience")
                .addConditionalEdges(
                        "audience",
                        edge_async(state ->
                                state.generateArtwork().orElse(false)
                                        ? "generate"
                                        : "skip"
                        ),
                        Map.of(
                                "generate", "artworkPrompt",
                                "skip", "forkPoint"
                        )
                )
                .addEdge("artworkPrompt", "artwork")
                .addEdge("artwork", "forkPoint")

                // Fan-out
                .addEdge("forkPoint", "cta")
                .addEdge("forkPoint", "socialPost")
                .addEdge("forkPoint", "email")

                // Fan-in: ArtworkPromptNode is the join point
                .addEdge("cta", "joinPoint")
                .addEdge("socialPost", "joinPoint")
                .addEdge("email", "joinPoint")

                // Continue after the join
                .addEdge("joinPoint", "publish")
                .addEdge("publish", END)
                .compile();
    }
}
