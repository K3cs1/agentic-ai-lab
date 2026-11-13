package com.nitan.agenticai.config;

import com.nitan.agenticai.nodes.CampaignNameNode;
import com.nitan.agenticai.state.CampaignState;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.StateGraph;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

public class CampaignConfig {

    public CompiledGraph<CampaignState> campaignGraph(CampaignNameNode campaignNameNode) throws Exception {
        return new StateGraph<>(CampaignState::new)
                .addNode(
                        "campaignName",
                        node_async(campaignNameNode::execute)
                )
                .addEdge(START, "campaignName")
                .addEdge("campaignName", END)
                .compile();
    }
}
