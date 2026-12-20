package com.emptycart.order_service.service;

import com.emptycart.order_service.client.*;
import com.emptycart.order_service.dto.OrderDtos;
import com.emptycart.order_service.client.RemoteDtos.CartLine;
import com.emptycart.order_service.client.RemoteDtos.CartView;
import com.emptycart.order_service.client.RemoteDtos.PaymentView;
import com.emptycart.order_service.domain.*;
import com.emptycart.order_service.dto.OrderDtos.*;
import com.emptycart.order_service.exception.SagaStepException;
import com.emptycart.order_service.repository.OrderRepository;
import com.emptycart.order_service.repository.SagaStateRepository;
import com.emptycart.order_service.saga.CompensationAction;
import com.emptycart.order_service.saga.CompensationPlan;
import com.emptycart.platform.commons.exception.BadRequestException;
import com.emptycart.platform.commons.exception.ConflictException;
import com.emptycart.platform.commons.exception.NotFoundException;
import com.emptycart.platform.commons.exception.ServiceUnavailableException;
import com.emptycart.platform.commons.model.PageResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orders;
    private final SagaStateRepository sagas;
    private final CartClient carts;
    private final StockClient stock;
    private final PaymentClient payments;
    private final UserAddressClient userAddresses;

    public OrderService(OrderRepository orders,SagaStateRepository sagas,CartClient carts,StockClient stock,PaymentClient payments, UserAddressClient userAddresses) {
        this.orders = orders;
        this.sagas = sagas;
        this.carts = carts;
        this.stock = stock;
        this.payments = payments;
        this.userAddresses = userAddresses;
    }

    public OrderResponse placeOrder(Long userId, String token, String idempotencyKey, OrderDtos.PlaceOrderRequest req) {
        log.debug("Received request to place order: {} ",userId);
        if((req.addressId()==null) == (req.shippingAddress()==null)){
            throw new BadRequestException("Provide either addressId or shippingAddress, not both");
        }
        if(idempotencyKey != null) {
            Optional<Order> existing = orders.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
            if(existing.isPresent()) {
                log.debug("Order already exists with idempotencyKey: {}",idempotencyKey);
                return OrderResponse.of(existing.get()); //// a retry gets the same order, no second charge
            }
        }
        CartView cart = carts.get(token);
        if(cart.items().isEmpty()){
            log.debug("No items in CartView");
            throw new BadRequestException("Cart is empty");
        }
        if(cart.hasUnavailableItems()){
            log.warn("Cart has unavailable items in CartView");
            throw  new ConflictException("Cart has unavailable items");
        }

        ShippingAddress shippingAddress = resolveShippingAddress(req, token);

        log.debug("Placing order: {} ",userId);
        Order order = new Order(userId, idempotencyKey);
        order.setShippingAddress(shippingAddress);
        for(CartLine line : cart.items()){
            order.addItem(new OrderItem(line.listingId(),line.productId(),line.productName(), line.shopName(), line.unitPrice(), line.quantity()));
        }
        log.debug("Placed order: {} ",order);
        orders.save(order);
        log.debug("Saved order: {} ",order);
        SagaState saga = sagas.save(new SagaState(order.getId()));
        log.info("saga started for order {}", order.getId());
        try{
            log.info("saga started");
            saga = advance(saga,SagaStep.RESERVING_STOCK);
            stock.reserve(order.getId(),cart.items(),token);
            saga = advance(saga,SagaStep.CHARGING_PAYMENT);
            PaymentView payment = payments.charge(order.getId(),order.getTotal(),token);
            if(!"SUCCESS".equals(payment.status())){
                throw new SagaStepException("Payment failed: "+ payment.failureReasons());
            }
            saga = advance(saga,SagaStep.CONFIRMING_STOCK);
            stock.confirm(order.getId(),token);

            order.setStatus(OrderStatus.CONFIRMED);
            order=orders.save(order);
            saga.complete();
            sagas.save(saga);
            log.info("Order {} confirmed", order.getId());
        }
        catch (RuntimeException e){
            failAndCompensate(order,saga,token,e);//always throws;
        }
        clearCartQuietly(token);
        return OrderResponse.of(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> mine(Long userId, int page, int size){
        Page<Order> result = orders.findByUserId(userId,
                PageRequest.of(Math.max(page,0), Math.min(Math.max(size,1),100),Sort.by(Sort.Direction.DESC,"id")));
        return new PageResponse<>(result.getContent().stream().map(OrderResponse::of).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(),result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id, Long userId, boolean admin){
        Optional<Order> order = admin ? orders.findById(id) :  orders.findByIdAndUserId(id,userId);
        return OrderResponse.of(order.orElseThrow(()->new NotFoundException("Order not found: "+id)));
    }

    private SagaState advance(SagaState saga,SagaStep next){
        saga.advanced(next);// the intent is saved BEFORE the remote call
        return sagas.save(saga);
    }

    private void  failAndCompensate(Order order, SagaState saga, String token, RuntimeException cause) {
        String reason = abbreviate(cause.getMessage());
        log.warn("Order {} failed at step {}: {}", order.getId(), saga.getStep(), reason);

        boolean allUndone = true;
        for (CompensationAction action : CompensationPlan.forStep(saga.getStep())) {
            try {
                switch (action) {
                    case REFUND_PAYMENT -> payments.refund(order.getId(), token);
                    case RELEASE_STOCK -> stock.release(order.getId(), token);
                }
            } catch (RuntimeException ce) {
                allUndone = false;
                log.error("Compensation {} failed for order {}", action, order.getId(), ce);
            }
        }
        order.setStatus(OrderStatus.FAILED);
        order.setFailureReason(reason);
        orders.save(order);
        if (allUndone) {
            saga.compensated(reason);
        } else {
            saga.compensationFailed(reason); //// a retry job would pick these up (not built yet)
        }

        sagas.save(saga);
        if (cause instanceof ServiceUnavailableException) {
            throw cause;
        }
        throw new ConflictException("Order failed: " + reason);
    }

    private void clearCartQuietly(String token) {
        try {
            carts.clear(token);
        }catch (RuntimeException e){
            log.warn("Order Confirmed but the cart could not  be cleared: {}", e.getMessage());
        }
    }
    private static String abbreviate(String message) {
        if(message==null)
        {
            return "Unknown error";
        }
        return message.length()>290 ? message.substring(0, 290) : message;
    }

    private ShippingAddress resolveShippingAddress(OrderDtos.PlaceOrderRequest req, String token){
        String note= trimOrNull(req.deliveryNote());
        if(req.addressId()!=null){
            RemoteDtos.UserAddressView addr = userAddresses.get(req.addressId(),token);
            return new ShippingAddress(
                    addr.id(),
                    addr.fullName(),
                    addr.phone(),
                    addr.line1(),
                    addr.line2(),
                    addr.landmark(),
                    addr.city(),
                    addr.state(),
                    addr.postalCode(),
                    addr.country(),
                    addr.label(),
                    note
            );
        }
        ShippingAddressInput in = req.shippingAddress();
        String country = trimOrNull(in.country());
        String label = trimOrNull(in.label());
        return new ShippingAddress(
                null,
                in.fullName().trim(),
                in.phone().trim(),
                in.line1().trim(),
                trimOrNull(in.line2()),
                trimOrNull(in.landmark()),
                in.city().trim(),
                in.state().trim(),
                in.postalCode().trim(),
                country != null ? country : "India",
                label != null ? label : "HOME",
                note
        );
    }

    private static String trimOrNull(String value){
        if(value==null)
        {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}