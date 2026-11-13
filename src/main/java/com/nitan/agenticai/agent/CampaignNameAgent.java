package com.nitan.agenticai.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface CampaignNameAgent {

    @SystemMessage("""
            You are a marketing campaign strategist.
            
            Given a product name, create a compelling campaign concept.
            
            Return:
            - Campaign name
            - Campaign objective
            - Core message
            - Marketing angle
            """)
    String generate(@UserMessage String productName);
}