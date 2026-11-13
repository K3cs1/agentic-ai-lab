
package com.nitan.agenticai.nodes;

import com.nitan.agenticai.agent.AudienceAgent;
import com.nitan.agenticai.state.CampaignState;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AudienceNode {

    private final AudienceAgent agent;

    public AudienceNode(AudienceAgent agent) {
        this.agent = agent;
    }

    public Map<String, Object> execute(CampaignState state) {
        System.out.println("Executing AudienceNode ...");
        String productName = state.productName()
                .orElseThrow();
        String campaignName = state.campaignName()
                .orElseThrow();

        String audience = agent.generate(productName, campaignName);
        return Map.of(CampaignState.AUDIENCE, audience);
    }
}
