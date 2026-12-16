package com.springboot.ratelimiter.base;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot.ratelimiter.user.service.RateLimiterService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
public class AbstractRestControllerTest extends AbstractTestContainerConfiguration {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @MockBean
    protected RateLimiterService rateLimiterService;

    protected String BASE_PATH = "/api/v1/users";

    @BeforeEach
    void setUpRateLimiter() {
        when(rateLimiterService.isAllowed()).thenReturn(true);
        when(rateLimiterService.isAllowed(anyString())).thenReturn(true);
    }
}
