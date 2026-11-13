package com.nitan.agenticai;

import com.nitan.agenticai.agent.SuperAgent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AgenticTest {

    @Autowired
    private SuperAgent superAgent;

    @Test
    void test() {
        String productName = "SuperWidget";
        String campaign = superAgent.generateCampaign(productName, true);
        System.out.println("\n\n " + campaign);
    }
}