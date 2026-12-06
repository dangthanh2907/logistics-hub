package dangthanh.logistics_hub.service;

import dangthanh.logistics_hub.repository.PushDeviceRepository;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class OrderPushListener {
    private static final Logger log = LoggerFactory.getLogger(OrderPushListener.class);
    private static final Map<String, String> MESSAGES = Map.of(
            "ASSIGNED", "Tài xế đã nhận đơn.",
            "ARRIVED_PICKUP", "Tài xế đã đến điểm lấy hàng.",
            "PICKED_UP", "Tài xế đã lấy hàng.",
            "ARRIVED_DELIVERY", "Tài xế đã đến điểm giao hàng.",
            "DELIVERED", "Đơn hàng đã được giao thành công.");

    private final PushDeviceRepository devices;
    private final ExpoPushTransport transport;

    public OrderPushListener(PushDeviceRepository devices, ExpoPushTransport transport) {
        this.devices = devices;
        this.transport = transport;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderStepChanged(OrderStepChanged event) {
        if (event.senderId() == null || event.orderId() == null || event.status() == null) return;
        String body = MESSAGES.get(event.status());
        if (body == null) return;
        try {
            for (String token : devices.findTokensBySenderId(event.senderId())) {
                if (token == null || token.isBlank()) continue;
                try {
                    transport.send(token, event, body);
                } catch (RuntimeException ignored) {
                    log.warn("Could not deliver an order push notification");
                }
            }
        } catch (RuntimeException ignored) {
            log.warn("Could not load order push recipients");
        }
    }
}
