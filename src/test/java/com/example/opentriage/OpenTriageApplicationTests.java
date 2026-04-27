package com.example.opentriage;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "huggingface.api-key=test-key",
    "huggingface.model=naidukr/opentriage"
})
class OpenTriageApplicationTests {

    @Test
    void contextLoads() {
    }
}
