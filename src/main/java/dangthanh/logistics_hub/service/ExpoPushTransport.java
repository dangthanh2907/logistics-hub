package dangthanh.logistics_hub.service;

import java.time.Duration;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class ExpoPushTransport {
    private static final String ENDPOINT = "https://exp.host/--/api/v2/push/send";
    private final RestClient client;

    public ExpoPushTransport() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        client = RestClient.builder().requestFactory(factory).build();
    }

    public ExpoPushTransport(RestClient client) {
        this.client = client;
    }

    public void send(String token, OrderStepChanged event, String body) {
        client.post().uri(ENDPOINT).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("to", token, "title", "Cập nhật đơn #" + event.orderId(), "body", body,
                        "channelId", "orders", "sound", "default",
                        "data", Map.of("orderId", event.orderId(), "status", event.status())))
                .retrieve().toBodilessEntity();
    }
}
