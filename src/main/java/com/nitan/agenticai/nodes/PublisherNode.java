
package com.nitan.agenticai.nodes;

import com.nitan.agenticai.agent.PublisherAgent;
import com.nitan.agenticai.state.CampaignState;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PublisherNode {

    private final PublisherAgent agent;

    public PublisherNode(PublisherAgent agent) {
        this.agent = agent;
    }

    public Map<String, Object> execute(CampaignState state) {
        boolean publishResult = agent.publishCampaign(
                state.productName().orElseThrow(),
                state.campaignName().orElseThrow(),
                state.socialPost().orElseThrow(),
                state.email().orElseThrow()
        );

        return Map.of(CampaignState.PUBLISH_RESULT, publishResult);
    }
}
