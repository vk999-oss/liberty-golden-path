package io.github.vk999oss.cutoff;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

/** Keeps a pod with invalid settings out of the load balancer, which also stops a bad rollout. */
@Readiness
@ApplicationScoped
public class SettingsReadyCheck implements HealthCheck {

    @Inject
    CutoffSettings settings;

    @Override
    public HealthCheckResponse call() {
        try {
            settings.calculator();
            return HealthCheckResponse.up("cutoff-settings");
        } catch (RuntimeException e) {
            return HealthCheckResponse.named("cutoff-settings").down()
                    .withData("error", String.valueOf(e.getMessage())).build();
        }
    }
}
