package client;

import config.DownstreamProperties;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class DownstreamClient {

    private final RestClient restClient;

    public DownstreamClient(DownstreamProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        if (properties.timeout() != null) {
            int timeoutMs = (int) Math.min(Integer.MAX_VALUE, properties.timeout().toMillis());
            requestFactory.setConnectTimeout(timeoutMs);
            requestFactory.setReadTimeout(timeoutMs);
        }

        RestClient.Builder builder = RestClient.builder().requestFactory(requestFactory);
        if (properties.baseUrl() != null && !properties.baseUrl().isBlank()) {
            builder.baseUrl(properties.baseUrl().trim());
        }
        this.restClient = builder.build();
    }

    public String notifyOrderClosed(UUID orderId) {
        String correlationId = currentCorrelationId();
        return restClient.post()
                .uri("/orders/{id}/closed", orderId)
                .header("X-Correlation-Id", correlationId)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new DownstreamRejectedException("downstream rejected order " + orderId);
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                    throw new DownstreamUnavailableException("downstream unavailable");
                })
                .body(String.class);
    }

    private String currentCorrelationId() {
        String mdc = MDC.get("correlationId");
        return (mdc != null && !mdc.isBlank()) ? mdc : UUID.randomUUID().toString();
    }

    public static class DownstreamUnavailableException extends RuntimeException {
        public DownstreamUnavailableException(String message) {
            super(message);
        }
    }

    public static class DownstreamRejectedException extends RuntimeException {
        public DownstreamRejectedException(String message) {
            super(message);
        }
    }
}