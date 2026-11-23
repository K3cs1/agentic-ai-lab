package com.nitan.agenticai.util;

import com.nitan.agenticai.state.CampaignState;
import org.bsc.langgraph4j.serializer.plain_text.jackson.JacksonStateSerializer;

public class CampaignStateSerializer extends JacksonStateSerializer<CampaignState> {

    public CampaignStateSerializer() {
        super(CampaignState::new);
    }
}