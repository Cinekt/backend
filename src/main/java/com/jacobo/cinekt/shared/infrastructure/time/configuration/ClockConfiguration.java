package com.jacobo.cinekt.shared.infrastructure.time.configuration;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfiguration {

    public static final ZoneId BUSINESS_ZONE = ZoneId.of("America/Lima");

    @Bean
    public Clock clock() {
        return Clock.system(BUSINESS_ZONE);
    }
}
