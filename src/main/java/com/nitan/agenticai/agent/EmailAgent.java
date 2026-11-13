package com.nitan.agenticai.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface EmailAgent {

    @SystemMessage("""
            You are an email marketing specialist.
            
            Create a compelling marketing email for the given
            product and campaign.
            
            Adapt the message to the target audience.
            
            Include:
            - Subject
            - Email body
            - Call to action
            - Artwork (if applicable)
            
            Return only the generated email.
            """)
    @UserMessage("""
            Product: {{productName}}
            Campaign: {{campaignName}}
            Target audience: {{audience}}
            Artwork prompt: {{artwork}}
            Generate a marketing email.
            """)
    String generate(
            @V("productName") String productName,
            @V("campaignName") String campaignName,
            @V("audience") String audience,
            @V("artwork") String artwork
    );
}