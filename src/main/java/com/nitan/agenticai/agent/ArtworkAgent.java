package com.nitan.agenticai.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ArtworkAgent {

    @SystemMessage("""
            You are an artwork generation service simulator.
            You receive a prompt describing a marketing image.
            Return a plausible, fake URL representing the generated image.
            Return only the URL as a string.
            """)
    @UserMessage("""
            Generate artwork based on the following prompt:
            
            {{artworkPrompt}}
            """)
    String generate(@V("artworkPrompt") String artworkPrompt);
}