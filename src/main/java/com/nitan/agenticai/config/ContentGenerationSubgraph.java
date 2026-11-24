package com.nitan.agenticai.config;

import com.nitan.agenticai.nodes.CtaNode;
import com.nitan.agenticai.nodes.EmailNode;
import com.nitan.agenticai.nodes.SocialPostNode;
import com.nitan.agenticai.state.CampaignState;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.StateGraph;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

public class ContentGenerationSubgraph {

    private final CtaNode ctaNode;
    private final SocialPostNode socialPostNode;
    private final EmailNode emailNode;
    private static final ExecutorService BRANCH_EXECUTOR = Executors.newFixedThreadPool(3);

    public ContentGenerationSubgraph(
            CtaNode ctaNode,
            SocialPostNode socialPostNode,
            EmailNode emailNode) {
        this.ctaNode = ctaNode;
        this.socialPostNode = socialPostNode;
        this.emailNode = emailNode;
    }

    public CompiledGraph<CampaignState> build() throws GraphStateException {

        return new StateGraph<>(
                Map.of(),
                CampaignState::new
        )
                .addNode("forkPoint", node_async(state -> Map.of()))
                .addNode("cta", node_async(ctaNode::execute))
                .addNode("socialPost", node_async(socialPostNode::execute))
                .addNode("email", node_async(emailNode::execute))

                .addEdge(START, "forkPoint")

                .addEdge("forkPoint", "cta")
                .addEdge("forkPoint", "socialPost")
                .addEdge("forkPoint", "email")

                .addEdge("cta", END)
                .addEdge("socialPost", END)
                .addEdge("email", END)

                .compile();
    }

    public static RunnableConfig configure(RunnableConfig parentConfig) {
        return RunnableConfig.builder(parentConfig)
                .addParallelNodeExecutor("forkPoint", BRANCH_EXECUTOR)
                .build();
    }
}