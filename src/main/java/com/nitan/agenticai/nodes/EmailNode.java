
package com.nitan.agenticai.nodes;

import com.nitan.agenticai.agent.EmailAgent;
import com.nitan.agenticai.state.CampaignState;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EmailNode {

    private final EmailAgent agent;

    public EmailNode(EmailAgent agent) {
        this.agent = agent;
    }

    public Map<String, Object> execute(CampaignState state) {
        String email = agent.generate(
                state.productName().orElseThrow(),
                state.campaignName().orElseThrow(),
                state.audience().orElseThrow(),
                state.artworkUrl().orElse("")
        );

        return Map.of(CampaignState.EMAIL, email);
    }
}
