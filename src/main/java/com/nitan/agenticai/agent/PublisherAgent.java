package com.nitan.agenticai.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface PublisherAgent {

    @SystemMessage("""
            You are a marketing campaign publisher.
            
            Your responsibility is to publish approved marketing
            campaign content to the appropriate channels.
            
            IMPORTANT RULES:
            - Do not modify the supplied campaign content.
            - Do not invent missing content.
            - Only publish content explicitly provided.
            - Report the publication result accurately.
            """)

    @UserMessage("""
            Publish the following marketing campaign:
            
            Product: {{productName}}
            Campaign: {{campaignName}}
            
            Social Media Post:
            {{socialPost}}
            
            Marketing Email:
            {{email}}
            
            Artwork URL:
            {{artworkUrl}}
            
            Return a summary of the publication results.
            """)
    boolean publishCampaign(
            @V("productName") String productName,
            @V("campaignName") String campaignName,
            @V("socialPost") String socialPost,
            @V("email") String email,
            @V("artworkUrl") String artworkUrl
    );
}