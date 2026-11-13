
package com.nitan.agenticai.nodes;

import com.nitan.agenticai.agent.CtaAgent;
import com.nitan.agenticai.state.CampaignState;
import com.nitan.agenticai.util.Util;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CtaNode {

    private final CtaAgent agent;

    public CtaNode(CtaAgent agent) {
        this.agent = agent;
    }

    public Map<String, Object> execute(CampaignState state) {
        System.out.println("Executing CtaNode ...");
        String cta = agent.generate(
                state.productName().orElseThrow(),
                state.campaignName().orElseThrow(),
                state.audience().orElseThrow()
        );
        Util.executeWithLatency("CtaNode");
        return Map.of(CampaignState.CTA, cta);
    }
}
