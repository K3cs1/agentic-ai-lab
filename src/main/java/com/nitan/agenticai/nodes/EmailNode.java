
package com.nitan.agenticai.nodes;

import com.nitan.agenticai.agent.EmailAgent;
import com.nitan.agenticai.state.CampaignState;
import com.nitan.agenticai.util.Util;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EmailNode {

    private final EmailAgent agent;

    public EmailNode(EmailAgent agent) {
        this.agent = agent;
    }

    public Map<String, Object> execute(CampaignState state) {
        System.out.println("Executing EmailNode ...");
        String email = agent.generate(
                state.productName().orElseThrow(),
                state.campaignName().orElseThrow(),
                state.audience().orElseThrow(),
                state.artworkUrl().orElse("")
        );
        Util.executeWithLatency("EmailNode");
        return Map.of(CampaignState.EMAIL, email);
    }
}
