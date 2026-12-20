package com.emptycart.order_service.service;

import com.emptycart.order_service.client.CartClient;
import com.emptycart.order_service.client.PaymentClient;
import com.emptycart.order_service.client.RemoteDtos.CartLine;
import com.emptycart.order_service.client.RemoteDtos.CartView;
import com.emptycart.order_service.client.RemoteDtos.PaymentView;
import com.emptycart.order_service.client.RemoteDtos.UserAddressView;
import com.emptycart.order_service.client.StockClient;
import com.emptycart.order_service.client.UserAddressClient;
import com.emptycart.order_service.domain.Order;
import com.emptycart.order_service.domain.OrderStatus;
import com.emptycart.order_service.domain.SagaState;
import com.emptycart.order_service.domain.ShippingAddress;
import com.emptycart.order_service.dto.OrderDtos.OrderResponse;
import com.emptycart.order_service.dto.OrderDtos.PlaceOrderRequest;
import com.emptycart.order_service.dto.OrderDtos.ShippingAddressInput;
import com.emptycart.order_service.repository.OrderRepository;
import com.emptycart.order_service.repository.SagaStateRepository;
import com.emptycart.platform.commons.exception.BadRequestException;
import com.emptycart.platform.commons.exception.ConflictException;
import com.emptycart.platform.commons.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orders;
    @Mock private SagaStateRepository sagas;
    @Mock private CartClient carts;
    @Mock private StockClient stock;
    @Mock private PaymentClient payments;
    @Mock private UserAddressClient userAddresses;

    @InjectMocks private OrderService service;

    private static final String TOKEN = "jwt-token";
    private static final Long USER_ID = 6L;

    private static CartView validCart() {
        CartLine line = new CartLine(10L, 1L, "Galaxy S24", "Acme Shop",
                new BigDecimal("1000.00"), 2, new BigDecimal("2000.00"), true);
        return new CartView(List.of(line), new BigDecimal("2000.00"), 1, false);
    }

    private static ShippingAddressInput inlineInput() {
        return new ShippingAddressInput(
                "Arjun Kushwah", "9584971012", "42 Vijay Nagar", "Near C21 Mall",
                "Metro Pillar 14", "Indore", "Madhya Pradesh", "452010", null, null);
    }

    private void stubOrderAndSagaSaves() {
        when(orders.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            if (o.getId() == null) {
                ReflectionTestUtils.setField(o, "id", 100L);
            }
            return o;
        });
        when(sagas.save(any(SagaState.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void rejectsWhenNeitherAddressIdNorInlineProvided() {
        PlaceOrderRequest req = new PlaceOrderRequest(null, null, null);
        assertThrows(BadRequestException.class,
                () -> service.placeOrder(USER_ID, TOKEN, "idem-key-123", req));
        verifyNoInteractions(orders, carts, userAddresses, stock, payments);
    }

    @Test
    void rejectsWhenBothAddressIdAndInlineProvided() {
        PlaceOrderRequest req = new PlaceOrderRequest(1L, inlineInput(), null);
        assertThrows(BadRequestException.class,
                () -> service.placeOrder(USER_ID, TOKEN, "idem-key-123", req));
        verifyNoInteractions(orders, carts, userAddresses, stock, payments);
    }

    @Test
    void returnsExistingOrderOnIdempotencyHitWithoutRemoteCalls() {
        Order existing = new Order(USER_ID, "idem-key-123");
        ReflectionTestUtils.setField(existing, "id", 55L);
        existing.setStatus(OrderStatus.CONFIRMED);
        existing.setShippingAddress(new ShippingAddress(
                1L, "Arjun", "9584971012", "Line 1", null, null,
                "Indore", "MP", "452010", "India", "HOME", null));

        when(orders.findByUserIdAndIdempotencyKey(USER_ID, "idem-key-123"))
                .thenReturn(Optional.of(existing));

        OrderResponse res = service.placeOrder(USER_ID, TOKEN, "idem-key-123",
                new PlaceOrderRequest(1L, null, null));

        assertEquals(55L, res.id());
        assertEquals(OrderStatus.CONFIRMED, res.status());
        assertEquals("452010", res.shippingAddress().postalCode());
        verifyNoInteractions(carts, userAddresses, stock, payments);
    }

    @Test
    void placesOrderWithSavedAddressIdAndSnapshotsAddress() {
        when(carts.get(TOKEN)).thenReturn(validCart());
        when(userAddresses.get(1L, TOKEN)).thenReturn(new UserAddressView(
                1L, "Arjun Kushwah", "9584971012", "42 Vijay Nagar", "Near C21",
                "Pillar 14", "Indore", "Madhya Pradesh", "452010", "India", "HOME", true));
        stubOrderAndSagaSaves();
        when(payments.charge(eq(100L), eq(new BigDecimal("2000.00")), eq(TOKEN)))
                .thenReturn(new PaymentView(100L, "SUCCESS", new BigDecimal("2000.00"), "txn-1", null));

        OrderResponse res = service.placeOrder(USER_ID, TOKEN, "idem-saved-1",
                new PlaceOrderRequest(1L, null, "Call on arrival"));

        assertEquals(OrderStatus.CONFIRMED, res.status());
        assertEquals(1L, res.shippingAddress().sourceAddressId());
        assertEquals("452010", res.shippingAddress().postalCode());
        assertEquals("Call on arrival", res.shippingAddress().deliveryNote());
        verify(stock).reserve(eq(100L), anyList(), eq(TOKEN));
        verify(stock).confirm(100L, TOKEN);
        verify(carts).clear(TOKEN);
    }

    @Test
    void placesOrderWithInlineAddressAndAppliesDefaultCountryAndLabel() {
        when(carts.get(TOKEN)).thenReturn(validCart());
        stubOrderAndSagaSaves();
        when(payments.charge(eq(100L), eq(new BigDecimal("2000.00")), eq(TOKEN)))
                .thenReturn(new PaymentView(100L, "SUCCESS", new BigDecimal("2000.00"), "txn-2", null));

        OrderResponse res = service.placeOrder(USER_ID, TOKEN, "idem-inline-1",
                new PlaceOrderRequest(null, inlineInput(), null));

        assertEquals(OrderStatus.CONFIRMED, res.status());
        assertNull(res.shippingAddress().sourceAddressId());
        assertEquals("India", res.shippingAddress().country());
        assertEquals("HOME", res.shippingAddress().label());
        verifyNoInteractions(userAddresses);
    }

    @Test
    void failsFastWhenSavedAddressNotFound() {
        when(carts.get(TOKEN)).thenReturn(validCart());
        when(userAddresses.get(999L, TOKEN)).thenThrow(new NotFoundException("Shipping Address Not Found: 999"));

        assertThrows(NotFoundException.class, () ->
                service.placeOrder(USER_ID, TOKEN, null, new PlaceOrderRequest(999L, null, null)));

        verifyNoInteractions(orders, sagas, stock, payments);
    }

    @Test
    void compensatesPaymentAndStockWhenPaymentDeclined() {
        when(carts.get(TOKEN)).thenReturn(validCart());
        when(userAddresses.get(1L, TOKEN)).thenReturn(new UserAddressView(
                1L, "Arjun", "9584971012", "42 Vijay Nagar", null, null,
                "Indore", "MP", "452010", "India", "HOME", true));
        stubOrderAndSagaSaves();
        when(payments.charge(eq(100L), eq(new BigDecimal("2000.00")), eq(TOKEN)))
                .thenReturn(new PaymentView(100L, "FAILED", new BigDecimal("2000.00"), null, "Insufficient funds"));

        assertThrows(ConflictException.class, () ->
                service.placeOrder(USER_ID, TOKEN, "idem-fail-1", new PlaceOrderRequest(1L, null, null)));

        verify(payments).refund(100L, TOKEN);
        verify(stock).release(100L, TOKEN);
        verify(stock, never()).confirm(anyLong(), anyString());
        verify(carts, never()).clear(anyString());
    }
}