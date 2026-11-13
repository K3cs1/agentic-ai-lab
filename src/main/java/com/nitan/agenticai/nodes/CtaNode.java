
package com.nitan.agenticai.nodes;

import com.nitan.agenticai.agent.CtaAgent;
import com.nitan.agenticai.state.CampaignState;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CtaNode {

    private final CtaAgent agent;

    public CtaNode(CtaAgent agent) {
        this.agent = agent;
    }

    public Map<String, Object> execute(CampaignState state) {
        String cta = agent.generate(
                state.productName().orElseThrow(),
                state.campaignName().orElseThrow(),
                state.audience().orElseThrow()
        );

        return Map.of(CampaignState.CTA, cta);
    }
}
