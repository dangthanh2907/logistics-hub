package dangthanh.logistics_hub;

import dangthanh.logistics_hub.repository.PushDeviceRepository;
import dangthanh.logistics_hub.service.ExpoPushTransport;
import dangthanh.logistics_hub.service.OrderPushListener;
import dangthanh.logistics_hub.service.OrderStepChanged;
import java.sql.Connection;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.event.TransactionalEventListenerFactory;
import org.springframework.transaction.support.TransactionTemplate;
import static org.mockito.Mockito.*;

class OrderPushListenerTest {
    private final PushDeviceRepository devices = mock(PushDeviceRepository.class);
    private final ExpoPushTransport transport = mock(ExpoPushTransport.class);
    private final OrderPushListener listener = new OrderPushListener(devices, transport);

    @ParameterizedTest
    @ValueSource(strings = {"ASSIGNED", "ARRIVED_PICKUP", "PICKED_UP", "ARRIVED_DELIVERY", "DELIVERED"})
    void sendsOnlyToSenderDevicesAndContinuesAfterFailure(String status) {
        var event = new OrderStepChanged(7L, 9L, status);
        when(devices.findTokensBySenderId(7L)).thenReturn(List.of("first", "second"));
        doThrow(new IllegalStateException()).when(transport).send(eq("first"), eq(event), anyString());
        listener.onOrderStepChanged(event);
        verify(devices).findTokensBySenderId(7L);
        verify(transport).send(eq("first"), eq(event), anyString());
        verify(transport).send(eq("second"), eq(event), anyString());
        verifyNoMoreInteractions(devices, transport);
    }

    @Test
    void ignoresUnsupportedSteps() {
        listener.onOrderStepChanged(new OrderStepChanged(7L, 9L, "PENDING"));
        verifyNoInteractions(devices, transport);
    }

    @Test
    void looksUpRecipientsOnlyAfterCommit() throws Exception {
        var source = mock(DataSource.class);
        when(source.getConnection()).thenReturn(mock(Connection.class));
        var tx = new TransactionTemplate(new DataSourceTransactionManager(source));
        var event = new OrderStepChanged(7L, 9L, "DELIVERED");
        try (var context = new AnnotationConfigApplicationContext()) {
            context.registerBean(TransactionalEventListenerFactory.class);
            context.registerBean(OrderPushListener.class, () -> listener);
            context.refresh();
            context.publishEvent(event);
            tx.executeWithoutResult(s -> { context.publishEvent(event); s.setRollbackOnly(); });
            tx.executeWithoutResult(s -> {
                context.publishEvent(event);
                verifyNoInteractions(devices, transport);
            });
            verify(devices).findTokensBySenderId(7L);
        }
    }
}
