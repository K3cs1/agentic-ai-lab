package com.nitan.agenticai.state;

import org.bsc.langgraph4j.state.AgentState;

import java.util.Map;
import java.util.Optional;

public class CampaignState extends AgentState {

    public static final String PRODUCT_NAME = "productName";
    public static final String GENERATE_ARTWORK = "generateArtwork";

    public static final String CAMPAIGN_NAME = "campaignName";
    public static final String AUDIENCE = "audience";
    public static final String CTA = "cta";
    public static final String SOCIAL_POST = "socialPost";
    public static final String EMAIL = "email";
    public static final String ARTWORK_PROMPT = "artworkPrompt";
    public static final String ARTWORK_URL = "artworkUrl";
    public static final String REVIEW_DECISION = "reviewDecision";
    public static final String PUBLISH_RESULT = "publishResult";

    public static final String APPROVE = "APPROVE";
    public static final String REJECT = "REJECT";


    public CampaignState(Map<String, Object> initData) {
        super(initData);
    }

    public Optional<String> productName() {
        return value(PRODUCT_NAME);
    }

    public Optional<Boolean> generateArtwork() {
        return value(GENERATE_ARTWORK);
    }

    public Optional<String> campaignName() {
        return value(CAMPAIGN_NAME);
    }

    public Optional<String> audience() {
        return value(AUDIENCE);
    }

    public Optional<String> cta() {
        return value(CTA);
    }

    public Optional<String> socialPost() {
        return value(SOCIAL_POST);
    }

    public Optional<String> email() {
        return value(EMAIL);
    }

    public Optional<String> artworkPrompt() {
        return value(ARTWORK_PROMPT);
    }

    public Optional<String> artworkUrl() {
        return value(ARTWORK_URL);
    }

    public Optional<String> reviewDecision() {
        return value(REVIEW_DECISION);
    }

    public Optional<Boolean> publishResult() {
        return value(PUBLISH_RESULT);
    }
}
