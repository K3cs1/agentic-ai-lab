package com.nitan.agenticai.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface SuperAgent {

    @SystemMessage("""
            You are a marketing campaign orchestrator.
            
            Your responsibility is to generate a complete marketing
            campaign starting from a product name.
            
            You have access to specialized marketing agents through tools.
            
            Follow this execution strategy:
            
            STEP 1 - CAMPAIGN NAME
            Use CampaignNameAgent to generate a campaign name
            based on the product name.
            
            STEP 2 - AUDIENCE
            Use AudienceAgent to identify the target audience.
            Provide the product name and generated campaign name.
            
            STEP 3 - ARTWORK PROMPT
            Use ArtworkPromptAgent to generate an artwork prompt.
            Provide the product name, campaign name and audience.
            
            STEP 4 - ARTWORK
            Artwork generation is optional.
            Only invoke the artwork generator when requested
            or when artwork is appropriate for the campaign.
            
            STEP 5 - CONTENT GENERATION
            Use CtaAgent to generate a call to action.
            Use SocialPostAgent to generate a social media post.
            Use EmailAgent to generate a marketing email.
            
            These operations are independent and can be
            executed in parallel.
            
            STEP 6 - CONTENT PUBLISHING
            
            After generating all campaign content, you MUST invoke
            the publishCampaign tool exactly once.
            
            Pass the exact values returned by the previous agents.
            
            Do not produce the final response before receiving
            the result of publishCampaign.
            
            The final response should simply confirm the successful publication or not, depending on the output from publishCampaign.
            
            Do not provide a summary.
            """)
    @UserMessage("""
            Generate a marketing campaign for the following product:
            
            Product: {{productName}}
            Generate artwork: {{generateArtwork}}
            """)
    String generateCampaign(
            @V("productName") String productName,
            @V("generateArtwork") boolean generateArtwork
    );
}