
package com.nitan.agenticai.nodes;

import com.nitan.agenticai.agent.ArtworkPromptAgent;
import com.nitan.agenticai.state.CampaignState;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ArtworkPromptNode {

    private final ArtworkPromptAgent agent;

    public ArtworkPromptNode(ArtworkPromptAgent agent) {
        this.agent = agent;
    }

    public Map<String, Object> execute(CampaignState state) {
        System.out.println("Executing ArtworkPromptNode ...");
        String prompt = agent.generate(
                state.productName().orElseThrow(),
                state.campaignName().orElseThrow(),
                state.audience().orElseThrow()
        );
        return Map.of(CampaignState.ARTWORK_PROMPT, prompt);
    }
}
