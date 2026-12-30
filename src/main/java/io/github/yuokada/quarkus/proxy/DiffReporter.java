package io.github.yuokada.quarkus.proxy;

import tools.jackson.databind.ObjectMapper;
import io.github.yuokada.quarkus.proxy.model.DiffEntry;
import io.github.yuokada.quarkus.proxy.model.ComparisonResult;
import io.github.yuokada.quarkus.proxy.model.UpstreamResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jboss.logging.Logger;
import tools.jackson.core.JacksonException;

@ApplicationScoped
public class DiffReporter {

    private static final Logger LOGGER = Logger.getLogger(DiffReporter.class);

    @Inject
    ObjectMapper objectMapper;

    @Inject
    ProxyConfig proxyConfig;

    public void report(
            String requestId,
            String clientRequestId,
            String method,
            String path,
            UpstreamResponse master,
            UpstreamResponse shadow,
            ComparisonResult result,
            List<DiffEntry> diffs) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("requestId", requestId);
        payload.put("clientRequestId", clientRequestId);
        payload.put("method", method);
        payload.put("path", path);
        payload.put("statusMaster", master.status());
        payload.put("statusShadow", shadow.status());
        payload.put("latencyMaster", master.latencyMs());
        payload.put("latencyShadow", shadow.latencyMs());
        payload.put("result", result.result().name());
        payload.put("diff", diffs);
        if (result.errorMessage() != null) {
            payload.put("error", result.errorMessage());
        }

        try {
            String json = objectMapper.writeValueAsString(payload);
            if (useLogger()) {
                LOGGER.info(json);
            } else {
                System.out.println(json);
            }
        } catch (JacksonException exception) {
            if (useLogger()) {
                LOGGER.error("{\"result\":\"ERROR\",\"message\":\"failed to serialize report\"}");
            } else {
                System.out.println("{\"result\":\"ERROR\",\"message\":\"failed to serialize report\"}");
            }
        }
    }

    private boolean useLogger() {
        String mode = proxyConfig.reporter().mode();
        return mode != null && mode.equalsIgnoreCase("logger");
    }
}
