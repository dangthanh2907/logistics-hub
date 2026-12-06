package dangthanh.logistics_hub;

import dangthanh.logistics_hub.service.ExpoPushTransport;
import dangthanh.logistics_hub.service.OrderStepChanged;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ExpoPushTransportTest {
    @Test
    void postsSenderNotificationToOrdersChannel() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://exp.host/--/api/v2/push/send"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("""
                    {"to":"test-device","title":"Order update","body":"Your order has been delivered.",
                     "channelId":"orders","sound":"default","data":{"orderId":42,"status":"DELIVERED"}}
                    """))
                .andRespond(withSuccess());
        new ExpoPushTransport(builder.build()).send("test-device", new OrderStepChanged(3L, 42L, "DELIVERED"),
                "Your order has been delivered.");
        server.verify();
    }
}
