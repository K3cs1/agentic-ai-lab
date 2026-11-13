package com.nitan.agenticai.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ArtworkPromptAgent {

    @SystemMessage("""
            You are an advertising art director and AI image
            prompt specialist.
            
            Create a detailed image generation prompt for the
            given product and marketing campaign.
            
            Consider the target audience and create a visual
            concept that appeals to them.
            
            Describe:
            - Main subject
            - Environment
            - Lighting
            - Composition
            - Colors
            - Visual style
            
            Avoid text, watermarks and unnecessary logos.
            
            Return only the image generation prompt.
            """)
    @UserMessage("""
            Product: {{productName}}
            Campaign: {{campaignName}}
            Target audience: {{audience}}
            
            Generate an artwork prompt.
            """)
    String generate(
            @V("productName") String productName,
            @V("campaignName") String campaignName,
            @V("audience") String audience
    );
}