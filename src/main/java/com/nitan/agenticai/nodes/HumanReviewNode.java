package com.nitan.agenticai.nodes;

import com.nitan.agenticai.state.CampaignState;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class HumanReviewNode {

    public Map<String, Object> execute(CampaignState state) {
        return Map.of();
    }
}