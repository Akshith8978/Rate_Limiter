package com.springboot.ratelimiter.base;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

class AbstractTestContainerConfiguration {

    @DynamicPropertySource
    private static void overrideProps(DynamicPropertyRegistry dynamicPropertyRegistry) {
        dynamicPropertyRegistry.add("spring.datasource.url",
                () -> "jdbc:h2:mem:ratelimiter;MODE=MySQL;DB_CLOSE_DELAY=-1");
        dynamicPropertyRegistry.add("spring.datasource.driver-class-name",
                () -> "org.h2.Driver");
        dynamicPropertyRegistry.add("spring.datasource.username", () -> "sa");
        dynamicPropertyRegistry.add("spring.datasource.password", () -> "");
        dynamicPropertyRegistry.add("spring.jpa.database-platform",
                () -> "org.hibernate.dialect.H2Dialect");
    }
}
