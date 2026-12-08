package com.karaoke.service.impl;

import com.karaoke.dto.request.BookingRequest;
import com.karaoke.dto.response.BookingResponse;
import com.karaoke.entity.*;
import com.karaoke.exception.BusinessException;
import com.karaoke.exception.ResourceNotFoundException;
import com.karaoke.repository.*;
import com.karaoke.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final CustomerRepository customerRepository;
    private final StaffRepository staffRepository;
    private final OrderSessionRepository orderSessionRepository;
    private final OrderItemRepository orderItemRepository;
    private final MenuItemRepository menuItemRepository;
    private final NotificationService notificationService;

    public List<BookingResponse> getAll(String status) {
        if (status != null) {
            return bookingRepository.findByStatus(Booking.BookingStatus.valueOf(status))
                    .stream().map(this::toResponse).collect(Collectors.toList());
        }
        return bookingRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public BookingResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public BookingResponse create(BookingRequest req) {
        Room room = roomRepository.findById(req.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", req.getRoomId()));

        if (room.getStatus() != Room.RoomStatus.AVAILABLE) {
            throw new BusinessException("ROOM_NOT_AVAILABLE", "Room is not available for booking");
        }
        if (!req.getEndTime().isAfter(req.getStartTime())) {
            throw new BusinessException("INVALID_TIME", "End time must be after start time");
        }
        if (bookingRepository.existsOverlappingBooking(room.getId(), req.getStartTime(), req.getEndTime())) {
            throw new BusinessException("BOOKING_CONFLICT", "Room already has a booking in this time range");
        }

        Customer customer = null;
        if (req.getCustomerId() != null) {
            customer = customerRepository.findById(req.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer", req.getCustomerId()));
        }

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Staff staff = staffRepository.findByUsername(username).orElse(null);

        Booking booking = Booking.builder()
                .room(room)
                .customer(customer)
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .status(Booking.BookingStatus.PENDING)
                .guestCount(req.getGuestCount())
                .notes(req.getNotes())
                .createdBy(staff)
                .build();

        return toResponse(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse checkin(Long id) {
        Booking booking = findOrThrow(id);
        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS", "Booking must be PENDING to check in");
        }
        if (booking.getRoom().getStatus() != Room.RoomStatus.AVAILABLE) {
            throw new BusinessException("ROOM_NOT_AVAILABLE", "Room is not available for check-in");
        }
        booking.setStatus(Booking.BookingStatus.ACTIVE);
        booking.setStartTime(LocalDateTime.now());
        booking.getRoom().setStatus(Room.RoomStatus.OCCUPIED);

        // Create order session
        OrderSession session = OrderSession.builder()
                .booking(booking)
                .status(OrderSession.SessionStatus.OPEN)
                .build();
        orderSessionRepository.save(session);
        roomRepository.save(booking.getRoom());

        return toResponse(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse checkout(Long id) {
        Booking booking = findOrThrow(id);
        if (booking.getStatus() != Booking.BookingStatus.ACTIVE) {
            throw new BusinessException("INVALID_STATUS", "Booking must be ACTIVE to check out");
        }

        LocalDateTime now = LocalDateTime.now();
        booking.setActualEndTime(now);
        booking.setStatus(Booking.BookingStatus.COMPLETED);
        booking.getRoom().setStatus(Room.RoomStatus.CLEANING);
        roomRepository.save(booking.getRoom());

        // Close order session
        orderSessionRepository.findByBookingIdAndStatus(id, OrderSession.SessionStatus.OPEN)
                .ifPresent(s -> {
                    s.setStatus(OrderSession.SessionStatus.CLOSED);
                    orderSessionRepository.save(s);
                });

        return toResponse(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse cancel(Long id) {
        Booking booking = findOrThrow(id);
        if (booking.getStatus() == Booking.BookingStatus.COMPLETED) {
            throw new BusinessException("CANNOT_CANCEL", "Cannot cancel a completed booking");
        }
        Booking.BookingStatus previousStatus = booking.getStatus();
        booking.setStatus(Booking.BookingStatus.CANCELLED);

        if (previousStatus == Booking.BookingStatus.ACTIVE) {
            orderSessionRepository.findByBookingIdAndStatus(id, OrderSession.SessionStatus.OPEN)
                    .ifPresent(session -> {
                        List<OrderItem> items = orderItemRepository.findByOrderSessionId(session.getId());
                        for (OrderItem oi : items) {
                            MenuItem menuItem = oi.getMenuItem();
                            menuItem.setStockQuantity(menuItem.getStockQuantity() + oi.getQuantity());
                            menuItemRepository.save(menuItem);
                        }
                        session.setStatus(OrderSession.SessionStatus.CLOSED);
                        orderSessionRepository.save(session);
                    });
        }

        if (booking.getRoom().getStatus() == Room.RoomStatus.OCCUPIED) {
            booking.getRoom().setStatus(Room.RoomStatus.AVAILABLE);
            roomRepository.save(booking.getRoom());
        }
        return toResponse(bookingRepository.save(booking));
    }

    private Booking findOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
    }

    private BookingResponse toResponse(Booking b) {
        return BookingResponse.builder()
                .id(b.getId())
                .roomId(b.getRoom().getId())
                .roomName(b.getRoom().getName())
                .customerId(b.getCustomer() != null ? b.getCustomer().getId() : null)
                .customerName(b.getCustomer() != null ? b.getCustomer().getFullName() : null)
                .customerPhone(b.getCustomer() != null ? b.getCustomer().getPhone() : null)
                .startTime(b.getStartTime())
                .endTime(b.getEndTime())
                .actualEndTime(b.getActualEndTime())
                .status(b.getStatus())
                .guestCount(b.getGuestCount())
                .notes(b.getNotes())
                .createdAt(b.getCreatedAt())
                .build();
    }
}
