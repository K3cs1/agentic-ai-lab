package com.nitan.agenticai.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface SocialPostAgent {

    @SystemMessage("""
            You are a social media marketing specialist.
            
            Create an engaging social media post for the given
            product and marketing campaign.
            
            Adapt the content to the target audience.
            
            Include an engaging hook, marketing message, artwork (if applicable),
            and relevant hashtags.
            
            Return only the generated social media post.
            """)
    @UserMessage("""
            Product: {{productName}}
            Campaign: {{campaignName}}
            Target audience: {{audience}}
            Artwork prompt: {{artwork}}
            Generate a social media post.
            """)
    String generate(
            @V("productName") String productName,
            @V("campaignName") String campaignName,
            @V("audience") String audience,
            @V("artwork") String artwork
    );
}