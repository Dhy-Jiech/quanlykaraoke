package com.karaoke.service.impl;

import com.karaoke.dto.request.PaymentRequest;
import com.karaoke.dto.response.InvoiceResponse;
import com.karaoke.entity.*;
import com.karaoke.exception.BusinessException;
import com.karaoke.exception.ResourceNotFoundException;
import com.karaoke.repository.*;
import com.karaoke.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final InvoiceRepository invoiceRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderSessionRepository orderSessionRepository;
    private final StaffRepository staffRepository;
    private final CustomerRepository customerRepository;
    private final VoucherRepository voucherRepository;
    private final CustomerServiceImpl customerService;
    private final NotificationService notificationService;

    @Value("${app.vat-rate:0.10}")
    private double vatRate;

    public InvoiceResponse preview(Long bookingId) {
        Booking booking = findBookingOrThrow(bookingId);
        return buildPreview(booking, null);
    }

    @Transactional
    public InvoiceResponse pay(Long bookingId, PaymentRequest req) {
        Booking booking = findBookingOrThrow(bookingId);

        Optional<Invoice> existing = invoiceRepository.findByBookingId(bookingId);
        if (existing.isPresent() && existing.get().getPaymentStatus() == Invoice.PaymentStatus.PAID) {
            throw new BusinessException("ALREADY_PAID", "Invoice already paid");
        }

        BigDecimal roomCharge = calculateRoomCharge(booking);
        BigDecimal foodCharge = calculateFoodCharge(bookingId);
        BigDecimal subtotal = roomCharge.add(foodCharge);

        BigDecimal discountAmount = BigDecimal.ZERO;
        String voucherCode = req.getVoucherCode();

        // Voucher discount
        if (voucherCode != null && !voucherCode.isBlank()) {
            Voucher voucher = voucherRepository.findByCodeAndIsActive(voucherCode, true)
                    .orElseThrow(() -> new BusinessException("INVALID_VOUCHER", "Voucher not found or inactive"));
            if (!voucher.isValid(subtotal, LocalDateTime.now())) {
                throw new BusinessException("VOUCHER_INVALID",
                        "Voucher is expired, usage limit reached, or order amount too low");
            }
            discountAmount = voucher.calculateDiscount(subtotal);
            voucher.setUsedCount(voucher.getUsedCount() + 1);
            voucherRepository.save(voucher);
        }

        // Loyalty tier discount
        BigDecimal loyaltyDiscount = BigDecimal.ZERO;
        if (booking.getCustomer() != null) {
            double rate = booking.getCustomer().getMembershipTier().getDiscountRate();
            loyaltyDiscount = subtotal.multiply(BigDecimal.valueOf(rate));
        }

        discountAmount = discountAmount.add(loyaltyDiscount);

        BigDecimal afterDiscount = subtotal.subtract(discountAmount).max(BigDecimal.ZERO);
        BigDecimal taxAmount = afterDiscount.multiply(BigDecimal.valueOf(vatRate)).setScale(0, RoundingMode.HALF_UP);
        BigDecimal total = afterDiscount.add(taxAmount);

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Staff staff = staffRepository.findByUsername(username).orElse(null);

        Invoice invoice = existing.orElseGet(Invoice::new);
        invoice.setBooking(booking);
        invoice.setCustomer(booking.getCustomer());
        invoice.setRoomCharge(roomCharge);
        invoice.setFoodCharge(foodCharge);
        invoice.setDiscountAmount(discountAmount);
        invoice.setLoyaltyDiscount(loyaltyDiscount);
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(total);
        invoice.setPaymentMethod(req.getPaymentMethod());
        invoice.setPaymentStatus(Invoice.PaymentStatus.PAID);
        invoice.setVoucherCode(voucherCode);
        invoice.setPaidAt(LocalDateTime.now());
        invoice.setNotes(req.getNotes());
        invoice.setCreatedBy(staff);

        invoiceRepository.save(invoice);

        // Ensure active booking is checked out and room transitions to CLEANING upon payment
        if (booking.getStatus() == Booking.BookingStatus.ACTIVE) {
            booking.setActualEndTime(LocalDateTime.now());
            booking.setStatus(Booking.BookingStatus.COMPLETED);
            booking.getRoom().setStatus(Room.RoomStatus.CLEANING);
            roomRepository.save(booking.getRoom());
            bookingRepository.save(booking);

            orderSessionRepository.findByBookingIdAndStatus(bookingId, OrderSession.SessionStatus.OPEN)
                    .ifPresent(s -> {
                        s.setStatus(OrderSession.SessionStatus.CLOSED);
                        orderSessionRepository.save(s);
                    });
        }

        // Add loyalty points to customer
        if (booking.getCustomer() != null) {
            customerService.addLoyaltyPoints(booking.getCustomer().getId(), total);
        }

        return toResponse(invoice);
    }

    public List<InvoiceResponse> getAll() {
        return invoiceRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public InvoiceResponse getByBookingId(Long bookingId) {
        return toResponse(invoiceRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice for booking", bookingId)));
    }

    private BigDecimal calculateRoomCharge(Booking booking) {
        LocalDateTime start = booking.getStartTime();
        LocalDateTime end = booking.getActualEndTime() != null ? booking.getActualEndTime() : LocalDateTime.now();
        long minutes = Duration.between(start, end).toMinutes();
        long hours = (long) Math.ceil(minutes / 60.0); // Round up
        if (hours < 1)
            hours = 1;
        return booking.getRoom().getHourlyRate().multiply(BigDecimal.valueOf(hours));
    }

    private BigDecimal calculateFoodCharge(Long bookingId) {
        BigDecimal total = orderItemRepository.sumTotalByBookingId(bookingId);
        return total != null ? total : BigDecimal.ZERO;
    }

    private InvoiceResponse buildPreview(Booking booking, PaymentRequest req) {
        BigDecimal roomCharge = calculateRoomCharge(booking);
        BigDecimal foodCharge = calculateFoodCharge(booking.getId());
        BigDecimal subtotal = roomCharge.add(foodCharge);

        BigDecimal loyaltyDiscount = BigDecimal.ZERO;
        if (booking.getCustomer() != null) {
            double rate = booking.getCustomer().getMembershipTier().getDiscountRate();
            loyaltyDiscount = subtotal.multiply(BigDecimal.valueOf(rate));
        }

        BigDecimal afterDiscount = subtotal.subtract(loyaltyDiscount).max(BigDecimal.ZERO);
        BigDecimal tax = afterDiscount.multiply(BigDecimal.valueOf(vatRate)).setScale(0, RoundingMode.HALF_UP);
        BigDecimal total = afterDiscount.add(tax);

        return InvoiceResponse.builder()
                .bookingId(booking.getId())
                .roomCharge(roomCharge)
                .foodCharge(foodCharge)
                .discountAmount(loyaltyDiscount)
                .loyaltyDiscount(loyaltyDiscount)
                .taxAmount(tax)
                .totalAmount(total)
                .paymentStatus(Invoice.PaymentStatus.PENDING)
                .build();
    }

    private Booking findBookingOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
    }

    private InvoiceResponse toResponse(Invoice inv) {
        return InvoiceResponse.builder()
                .id(inv.getId())
                .bookingId(inv.getBooking().getId())
                .roomCharge(inv.getRoomCharge())
                .foodCharge(inv.getFoodCharge())
                .discountAmount(inv.getDiscountAmount())
                .loyaltyDiscount(inv.getLoyaltyDiscount())
                .taxAmount(inv.getTaxAmount())
                .totalAmount(inv.getTotalAmount())
                .paymentMethod(inv.getPaymentMethod())
                .paymentStatus(inv.getPaymentStatus())
                .voucherCode(inv.getVoucherCode())
                .paidAt(inv.getPaidAt())
                .notes(inv.getNotes())
                .build();
    }
}
