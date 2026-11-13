package com.nitan.agenticai.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface AudienceAgent {

    @SystemMessage("""
            You are a marketing strategist.
            
            Identify the ideal target audience for the given product
            and marketing campaign.
            
            Consider demographics, interests, needs, pain points
            and purchasing motivations.
            
            Return a concise but meaningful target audience description.
            """)
    @UserMessage("""
            Product: {{productName}}
            Campaign: {{campaignName}}
            
            Identify the target audience.
            """)
    String generate(
            @V("productName") String productName,
            @V("campaignName") String campaignName
    );
}