
package com.nitan.agenticai.nodes;

import com.nitan.agenticai.agent.ArtworkAgent;
import com.nitan.agenticai.state.CampaignState;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ArtworkNode {

    private final ArtworkAgent agent;

    public ArtworkNode(ArtworkAgent agent) {
        this.agent = agent;
    }

    public Map<String, Object> execute(CampaignState state) {

        System.out.println("Executing ArtworkNode ...");

        String prompt = state.artworkPrompt().orElseThrow();

        String artworkUrl = agent.generate(prompt);
        
        return Map.of(CampaignState.ARTWORK_URL, artworkUrl);
    }
}
