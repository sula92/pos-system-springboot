package com.idet.pos.actuator.health;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Demo custom health check for Spring Boot Actuator.
 *
 * By implementing {@link HealthIndicator}, this bean is automatically picked up by Actuator
 * and exposed as a named health component ("demo") under the health endpoint.
 */
@Component
public class DemoHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        // In a real system, this is where you would check external dependencies
        // such as DB connectivity, a message broker, or third-party API availability.
        boolean demoDependencyAvailable = true;

        if (demoDependencyAvailable) {
            return Health.up()
                    .withDetail("check", "Demo dependency is reachable")
                    .withDetail("checkedAt", Instant.now().toString())
                    .build();
        }

        return Health.down()
                .withDetail("check", "Demo dependency is not reachable")
                .withDetail("checkedAt", Instant.now().toString())
                .build();
    }
}

