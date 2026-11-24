package com.nitan.agenticai.config;

import com.nitan.agenticai.nodes.*;
import com.nitan.agenticai.state.CampaignState;
import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.StateGraph;

import java.util.Map;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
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
            HumanReviewNode humanReviewNode,
            PublisherNode publisherNode,
            CompileConfig campaignCompileConfig
    ) throws Exception {


        ContentGenerationSubgraph contentGenerationSubgraph = new ContentGenerationSubgraph(
                ctaNode,
                socialPostNode,
                emailNode
        );

        return new StateGraph<>(CampaignState::new)

                // Register nodes
                .addNode("campaignName", node_async(campaignNameNode::execute))
                .addNode("audience", node_async(audienceNode::execute))
                .addNode("artworkPrompt", node_async(artworkPromptNode::execute))
                .addNode("artwork", node_async(artworkNode::execute))

                .addNode("humanReview", node_async(humanReviewNode::execute))
                .addNode("publish", node_async(publisherNode::execute))
                .addNode("contentGeneration", contentGenerationSubgraph.build())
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
                                "skip", "contentGeneration"
                        )
                )
                .addEdge("artworkPrompt", "artwork")
                .addEdge("artwork", "contentGeneration")

                .addEdge("contentGeneration", "humanReview")

                .addConditionalEdges(
                        "humanReview",
                        edge_async(state -> {
                            String decision = state.reviewDecision().orElseThrow();

                            if (CampaignState.APPROVE.equals(decision)) {
                                return "approve";
                            }

                            return "reject";
                        }),
                        Map.of(
                                "reject", END,
                                "approve", "publish"
                        )
                )

                .addEdge("publish", END)
                .compile(campaignCompileConfig);
    }
}
