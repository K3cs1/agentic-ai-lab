package com.nitan.agenticai.state;

import org.bsc.langgraph4j.state.AgentState;

import java.util.Map;
import java.util.Optional;

public class CampaignState extends AgentState {

    public static final String PRODUCT_NAME = "productName";
    public static final String CAMPAIGN_NAME = "campaignName";

    public CampaignState(Map<String, Object> initData) {
        super(initData);
    }

    public Optional<String> productName() {
        return value(PRODUCT_NAME);
    }

    public Optional<String> campaignName() {
        return value(CAMPAIGN_NAME);
    }
}
