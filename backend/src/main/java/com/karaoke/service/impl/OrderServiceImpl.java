package com.karaoke.service.impl;

import com.karaoke.dto.request.OrderItemRequest;
import com.karaoke.dto.response.OrderResponse;
import com.karaoke.entity.*;
import com.karaoke.exception.BusinessException;
import com.karaoke.exception.ResourceNotFoundException;
import com.karaoke.repository.*;
import com.karaoke.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl {

    private final OrderSessionRepository orderSessionRepository;
    private final OrderItemRepository orderItemRepository;
    private final MenuItemRepository menuItemRepository;
    private final BookingRepository bookingRepository;
    private final NotificationService notificationService;

    public OrderResponse getOrder(Long bookingId) {
        OrderSession session = getOpenSession(bookingId);
        List<OrderItem> items = orderItemRepository.findByOrderSessionId(session.getId());
        return buildResponse(session, items);
    }

    @Transactional
    public OrderResponse addItem(Long bookingId, OrderItemRequest req) {
        MenuItem item = menuItemRepository.findById(req.getMenuItemId())
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", req.getMenuItemId()));

        if (!item.getIsAvailable()) {
            throw new BusinessException("ITEM_UNAVAILABLE", "Menu item is not available");
        }
        if (item.getStockQuantity() < req.getQuantity()) {
            throw new BusinessException("INSUFFICIENT_STOCK",
                    "Only " + item.getStockQuantity() + " " + item.getUnit() + " left in stock");
        }

        OrderSession session = getOpenSession(bookingId);

        // Check if item already in order (update qty instead)
        List<OrderItem> existingItems = orderItemRepository.findByOrderSessionId(session.getId());
        OrderItem existing = existingItems.stream()
                .filter(oi -> oi.getMenuItem().getId().equals(req.getMenuItemId()))
                .findFirst().orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + req.getQuantity());
            orderItemRepository.save(existing);
        } else {
            OrderItem newItem = OrderItem.builder()
                    .orderSession(session)
                    .menuItem(item)
                    .quantity(req.getQuantity())
                    .unitPrice(item.getPrice())
                    .note(req.getNote())
                    .build();
            orderItemRepository.save(newItem);
        }

        // Deduct stock
        item.setStockQuantity(item.getStockQuantity() - req.getQuantity());
        menuItemRepository.save(item);

        // Low stock check
        if (item.isLowStock()) {
            notificationService.createLowStockAlert(item.getName(), item.getStockQuantity());
        }

        return getOrder(bookingId);
    }

    @Transactional
    public OrderResponse removeItem(Long bookingId, Long itemId) {
        OrderItem orderItem = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem", itemId));

        // Restore stock
        MenuItem menuItem = orderItem.getMenuItem();
        menuItem.setStockQuantity(menuItem.getStockQuantity() + orderItem.getQuantity());
        menuItemRepository.save(menuItem);

        orderItemRepository.delete(orderItem);
        return getOrder(bookingId);
    }

    @Transactional
    public OrderResponse updateItem(Long bookingId, Long itemId, int newQuantity) {
        OrderItem orderItem = orderItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem", itemId));

        int diff = newQuantity - orderItem.getQuantity();
        MenuItem menuItem = orderItem.getMenuItem();

        if (diff > 0 && menuItem.getStockQuantity() < diff) {
            throw new BusinessException("INSUFFICIENT_STOCK", "Not enough stock");
        }

        menuItem.setStockQuantity(menuItem.getStockQuantity() - diff);
        menuItemRepository.save(menuItem);
        orderItem.setQuantity(newQuantity);
        orderItemRepository.save(orderItem);

        return getOrder(bookingId);
    }

    private OrderSession getOpenSession(Long bookingId) {
        bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));
        return orderSessionRepository.findByBookingIdAndStatus(bookingId, OrderSession.SessionStatus.OPEN)
                .orElseThrow(() -> new BusinessException("NO_OPEN_SESSION", "No open order session for this booking"));
    }

    private OrderResponse buildResponse(OrderSession session, List<OrderItem> items) {
        BigDecimal total = items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<OrderResponse.OrderItemDetail> details = items.stream().map(oi -> OrderResponse.OrderItemDetail.builder()
                .id(oi.getId())
                .menuItemId(oi.getMenuItem().getId())
                .menuItemName(oi.getMenuItem().getName())
                .unit(oi.getMenuItem().getUnit())
                .quantity(oi.getQuantity())
                .unitPrice(oi.getUnitPrice())
                .subtotal(oi.getSubtotal())
                .note(oi.getNote())
                .build()).collect(Collectors.toList());

        return OrderResponse.builder()
                .sessionId(session.getId())
                .bookingId(session.getBooking().getId())
                .status(session.getStatus())
                .items(details)
                .total(total)
                .build();
    }
}
