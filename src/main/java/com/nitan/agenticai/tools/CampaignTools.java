package com.nitan.agenticai.tools;

import com.nitan.agenticai.agent.*;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

public class CampaignTools {

    private final CampaignNameAgent campaignNameAgent;
    private final AudienceAgent audienceAgent;
    private final CtaAgent ctaAgent;
    private final SocialPostAgent socialPostAgent;
    private final EmailAgent emailAgent;
    private final ArtworkPromptAgent artworkPromptAgent;
    private final ArtworkAgent artworkAgent;
    private final PublisherAgent publisherAgent;

    public CampaignTools(
            CampaignNameAgent campaignNameAgent,
            AudienceAgent audienceAgent,
            ArtworkPromptAgent artworkPromptAgent,
            ArtworkAgent artworkAgent,
            CtaAgent ctaAgent,
            SocialPostAgent socialPostAgent,
            EmailAgent emailAgent,
            PublisherAgent publisherAgent
    ) {
        this.campaignNameAgent = campaignNameAgent;
        this.audienceAgent = audienceAgent;
        this.ctaAgent = ctaAgent;
        this.socialPostAgent = socialPostAgent;
        this.emailAgent = emailAgent;
        this.artworkPromptAgent = artworkPromptAgent;
        this.artworkAgent = artworkAgent;
        this.publisherAgent = publisherAgent;
    }

    @Tool("Generates a campaign name for a product")
    public String generateCampaignName(@P("Product name") String productName) {
        return campaignNameAgent.generate(productName);
    }

    @Tool("Identifies the target audience for a campaign")
    public String generateAudience(
            @P("Product name") String productName,
            @P("Campaign name") String campaignName) {
        return audienceAgent.generate(
                productName,
                campaignName
        );
    }

    @Tool("Generates a call to action for a campaign")
    public String generateCta(
            @P("Product name") String productName,
            @P("Campaign name") String campaignName,
            @P("Target audience") String audience) {
        return ctaAgent.generate(
                productName,
                campaignName,
                audience
        );
    }

    @Tool("Generates a social media post for a campaign")
    public String generateSocialPost(
            @P("Product name") String productName,
            @P("Campaign name") String campaignName,
            @P("Target audience") String audience,
            @P("Artwork") String artwork) {
        return socialPostAgent.generate(
                productName,
                campaignName,
                audience,
                artwork
        );
    }

    @Tool("Generates a marketing email for a campaign")
    public String generateEmail(
            @P("Product name") String productName,
            @P("Campaign name") String campaignName,
            @P("Target audience") String audience,
            @P("Artwork") String artwork) {
        return emailAgent.generate(
                productName,
                campaignName,
                audience,
                artwork
        );
    }

    @Tool("Generates an artwork prompt for a campaign")
    public String generateArtworkPrompt(
            @P("Product name") String productName,
            @P("Campaign name") String campaignName,
            @P("Target audience") String audience) {
        return artworkPromptAgent.generate(
                productName,
                campaignName,
                audience
        );
    }

    @Tool
    public boolean publishCampaign(
            @P("Product name") String productName,
            @P("Campaign name") String campaignName,
            @P("Social media post") String socialPost,
            @P("Marketing email") String email,
            @P("Artwork URL") String artworkUrl) {
        return publisherAgent.publishCampaign(
                productName,
                campaignName,
                socialPost,
                email,
                artworkUrl
        );
    }

    @Tool("Generate marketing artwork using the supplied artwork prompt")
    public String generateArtwork(
            @P("The artwork generation prompt") String artworkPrompt
    ) {
        return artworkAgent.generate(artworkPrompt);
    }
}