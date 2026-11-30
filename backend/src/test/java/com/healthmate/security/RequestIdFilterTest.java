package com.healthmate.security;

import com.healthmate.controller.HealthController;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RequestIdFilterTest {

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new HealthController())
            .addFilters(new RequestIdFilter())
            .build();

    @Test
    void echoesProvidedRequestId() throws Exception {
        mockMvc.perform(get("/api/health").header("X-Request-ID", "corr-123"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-ID", "corr-123"));
    }

    @Test
    void generatesUuidWhenHeaderMissing() throws Exception {
        String requestId = mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getHeader("X-Request-ID");

        assertThat(requestId).isNotEmpty();
        assertThat(UUID.fromString(requestId)).isNotNull();
    }
}
