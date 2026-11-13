package com.nitan.agenticai.config;

import com.nitan.agenticai.nodes.*;
import com.nitan.agenticai.state.CampaignState;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.StateGraph;

import java.util.Map;

import static org.bsc.langgraph4j.GraphDefinition.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

public class CampaignConfig {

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

                .addNode("joinPoint", node_async(state -> Map.of())) // Define the join point

                // Connect nodes serially
                .addEdge(START, "campaignName")
                .addEdge("campaignName", "audience")
                .addEdge("audience", "artworkPrompt")
                .addEdge("artworkPrompt", "artwork")
                // Fan-out
                .addEdge("artwork", "cta")
                .addEdge("artwork", "socialPost")
                .addEdge("artwork", "email")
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
