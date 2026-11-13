
package com.nitan.agenticai.nodes;

import com.nitan.agenticai.agent.SocialPostAgent;
import com.nitan.agenticai.state.CampaignState;
import com.nitan.agenticai.util.Util;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SocialPostNode {

    private final SocialPostAgent agent;

    public SocialPostNode(SocialPostAgent agent) {
        this.agent = agent;
    }

    public Map<String, Object> execute(CampaignState state) {
        System.out.println("Executing SocialPostNode ...");
        String socialPost = agent.generate(
                state.productName().orElseThrow(),
                state.campaignName().orElseThrow(),
                state.audience().orElseThrow(),
                state.artworkUrl().orElse("")
        );
        Util.executeWithLatency("SocialPostNode");
        return Map.of(CampaignState.SOCIAL_POST, socialPost);
    }
}
