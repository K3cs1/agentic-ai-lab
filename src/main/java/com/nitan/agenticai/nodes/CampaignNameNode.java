package com.nitan.agenticai.nodes;

import com.nitan.agenticai.agent.CampaignNameAgent;
import com.nitan.agenticai.state.CampaignState;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CampaignNameNode {

    private final CampaignNameAgent campaignNameAgent;

    public CampaignNameNode(CampaignNameAgent campaignNameAgent) {
        this.campaignNameAgent = campaignNameAgent;
    }

    public Map<String, Object> execute(CampaignState state) {

        String productName = state.productName()
                .orElseThrow(() ->
                        new IllegalArgumentException("Product name is missing"));

        String campaignName = campaignNameAgent.generate(productName);

        return Map.of(
                CampaignState.CAMPAIGN_NAME,
                campaignName
        );
    }
}
