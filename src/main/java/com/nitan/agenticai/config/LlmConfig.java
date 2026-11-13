package com.nitan.agenticai.config;

import com.nitan.agenticai.agent.*;
import com.nitan.agenticai.tools.CampaignTools;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class LlmConfig {

    private static final String BASE_OLLAMA_URL = "http://localhost:11434";
    private static final String CHAT_MODEL = "qwen2.5";

    @Bean
    ChatModel chatLanguageModel() {
        return OllamaChatModel.builder()
                .baseUrl(BASE_OLLAMA_URL)
                .modelName(CHAT_MODEL)
                .temperature(0.2)
                .build();
    }

    @Bean
    CampaignNameAgent campaignNameAgent() {
        return productName -> {
            System.out.println("Generating campaign name for: " + productName);
            return productName + " AI Revolution";
        };
    }

    @Bean
    AudienceAgent audienceAgent() {
        return (productName, campaignName) -> {
            System.out.println("Generating audience for: " + productName + ", campaign: " + campaignName);
            return "Tech-savvy professionals aged 25-40, interested in AI and productivity tools like " + productName;
        };
    }

    @Bean
    CtaAgent ctaAgent() {
        return (productName, campaignName, audience) -> {
            System.out.println("Generating CTA for: " + productName + ", campaign: " + campaignName + ", audience: " + audience);
            return "Get your " + productName + " today!";
        };
    }

    @Bean
    SocialPostAgent socialPostAgent() {
        return (productName, campaignName, audience, artwork) -> {
            System.out.println("Generating social post for: " + productName + ", campaign: " + campaignName + ", audience: " + audience + ", artwork: " + artwork);
            return "Exciting news! Our latest product, " + productName + ", is here to revolutionize your workflow. Join the AI revolution today!\n" + artwork + "\n#AI #Productivity #Innovation";
        };
    }

    @Bean
    EmailAgent emailAgent() {
        return (productName, campaignName, audience, artwork) -> {
            System.out.println("Generating email for: " + productName + ", campaign: " + campaignName + ", audience: " + audience + ", artwork: " + artwork);
            return "Dear " + audience + ",\n\nWe are thrilled to introduce our latest product, " + productName + ".\n" + artwork + "\nIt is designed to revolutionize your workflow and boost productivity. Don't miss out on this opportunity to join the AI revolution!\n\nBest regards,\nThe " + productName + " Team";
        };
    }

    @Bean
    ArtworkPromptAgent artworkPromptAgent() {
        return (productName, campaignName, audience) -> {
            System.out.println("Generating artwork prompt for: " + productName + ", campaign: " + campaignName + ", audience: " + audience);
            return "Create an artwork that represents the innovative spirit of " + productName + " and its impact on " + audience + ".";
        };
    }

    @Bean
    ArtworkAgent artworkAgent() {
        return (artworkPrompt) -> {
            System.out.println("Generating artwork based on prompt: " + artworkPrompt);
            return "https://fakeimageurl.com/generated_artwork.png";
        };
    }

    @Bean
    PublisherAgent publisherAssistant() {
        return (productName, campaignName, socialPost, email, artworkUrl) -> {
            System.out.println("\nPublishing campaign for: " + productName + ", campaign: " + campaignName);
            System.out.println("Artwork URL: " + artworkUrl);
            System.out.println("Social Post: " + socialPost);
            System.out.println("Email: " + email);
            return true;
        };
    }

    @Bean
    CampaignTools campaignTools(
            CampaignNameAgent campaignNameAgent,
            AudienceAgent audienceAgent,
            CtaAgent ctaAgent,
            SocialPostAgent socialPostAgent,
            EmailAgent emailAgent,
            ArtworkPromptAgent artworkPromptAgent,
            ArtworkAgent artworkAgent,
            PublisherAgent publisherAgent) {
        return new CampaignTools(
                campaignNameAgent,
                audienceAgent,
                artworkPromptAgent,
                artworkAgent,
                ctaAgent,
                socialPostAgent,
                emailAgent,
                publisherAgent
        );
    }

    @Bean
    SuperAgent superAgent(ChatModel chatModel, CampaignTools campaignTools) {
        return AiServices.builder(SuperAgent.class)
                .chatModel(chatModel)
                .tools(campaignTools)
                .build();
    }
}