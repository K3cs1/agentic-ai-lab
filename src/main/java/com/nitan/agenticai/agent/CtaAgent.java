package com.nitan.agenticai.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface CtaAgent {

    @SystemMessage("""
            You are a marketing copywriter.
            
            Generate a compelling call to action for the given
            product and campaign, targeting the specified audience.
            
            Keep it concise, engaging and conversion-oriented.
            Return only the generated CTA.
            """)
    @UserMessage("""
            Product: {{productName}}
            Campaign: {{campaignName}}
            Target audience: {{audience}}
            
            Generate a call to action.
            """)
    String generate(
            @V("productName") String productName,
            @V("campaignName") String campaignName,
            @V("audience") String audience
    );
}