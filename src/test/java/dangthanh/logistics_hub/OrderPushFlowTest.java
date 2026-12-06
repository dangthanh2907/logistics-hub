package dangthanh.logistics_hub;

import dangthanh.logistics_hub.entity.*;
import dangthanh.logistics_hub.repository.*;
import dangthanh.logistics_hub.service.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderPushFlowTest {
    @Test void driverPickupPublishesToSenderOnlyOnce() {
        var orders = mock(OrderRepository.class);
        var drivers = mock(DriverRepository.class);
        var events = mock(ApplicationEventPublisher.class);
        var service = new OrderService(orders, mock(UserRepository.class), drivers, mock(CloudinaryService.class), events);
        var driver = new DriverProfile();
        driver.setDriveid(7L);
        driver.setUser(new User());
        var sender = new User();
        sender.setUser_Id(3L);
        var order = new Order();
        order.setOrderId(1L);
        order.setUser(sender);
        order.setDriverprofile(driver);
        order.setStatus("ARRIVED_PICKUP");
        when(orders.findForUpdate(1L)).thenReturn(Optional.of(order));
        when(orders.save(order)).thenReturn(order);
        when(drivers.findByUser_PhoneNumber("driver")).thenReturn(Optional.of(driver));
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("driver", null));
        try {
            service.changestatusArrived_pickedup(1L);
            assertThrows(RuntimeException.class, () -> service.changestatusArrived_pickedup(1L));
            verify(events).publishEvent(new OrderStepChanged(3L, 1L, "PICKED_UP"));
            verifyNoMoreInteractions(events);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
