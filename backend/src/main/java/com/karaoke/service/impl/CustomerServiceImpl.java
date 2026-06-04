package com.karaoke.service.impl;

import com.karaoke.dto.request.CustomerRequest;
import com.karaoke.dto.response.CustomerResponse;
import com.karaoke.entity.Customer;
import com.karaoke.exception.BusinessException;
import com.karaoke.exception.ResourceNotFoundException;
import com.karaoke.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl {

    private final CustomerRepository customerRepository;

    public Page<CustomerResponse> search(String query, int page, int size) {
        return customerRepository.searchCustomers(
                query != null ? query : "", PageRequest.of(page, size))
                .map(this::toResponse);
    }

    public CustomerResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public CustomerResponse create(CustomerRequest req) {
        if (customerRepository.existsByPhone(req.getPhone())) {
            throw new BusinessException("PHONE_EXISTS", "Phone number already registered");
        }
        Customer c = Customer.builder()
                .fullName(req.getFullName())
                .phone(req.getPhone())
                .email(req.getEmail())
                .birthday(req.getBirthday())
                .loyaltyPoints(0)
                .membershipTier(Customer.MembershipTier.BASIC)
                .totalSpent(BigDecimal.ZERO)
                .build();
        return toResponse(customerRepository.save(c));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest req) {
        Customer c = findOrThrow(id);
        if (!c.getPhone().equals(req.getPhone()) && customerRepository.existsByPhone(req.getPhone())) {
            throw new BusinessException("PHONE_EXISTS", "Phone number already registered");
        }
        c.setFullName(req.getFullName());
        c.setPhone(req.getPhone());
        c.setEmail(req.getEmail());
        c.setBirthday(req.getBirthday());
        return toResponse(customerRepository.save(c));
    }

    /** Add points after payment; upgrades tier if needed */
    @Transactional
    public void addLoyaltyPoints(Long customerId, BigDecimal amountPaid) {
        Customer c = findOrThrow(customerId);
        int points = amountPaid.divide(BigDecimal.valueOf(10000)).intValue();
        c.setLoyaltyPoints(c.getLoyaltyPoints() + points);
        c.setTotalSpent(c.getTotalSpent().add(amountPaid));
        c.setMembershipTier(calculateTier(c.getLoyaltyPoints()));
        customerRepository.save(c);
    }

    @Transactional
    public int redeemPoints(Long customerId, int points) {
        Customer c = findOrThrow(customerId);
        if (c.getLoyaltyPoints() < points) {
            throw new BusinessException("NOT_ENOUGH_POINTS", "Not enough loyalty points");
        }
        c.setLoyaltyPoints(c.getLoyaltyPoints() - points);
        customerRepository.save(c);
        return c.getLoyaltyPoints();
    }

    private Customer.MembershipTier calculateTier(int points) {
        if (points >= 2000)
            return Customer.MembershipTier.DIAMOND;
        if (points >= 500)
            return Customer.MembershipTier.GOLD;
        if (points >= 100)
            return Customer.MembershipTier.SILVER;
        return Customer.MembershipTier.BASIC;
    }

    private Customer findOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .fullName(c.getFullName())
                .phone(c.getPhone())
                .email(c.getEmail())
                .birthday(c.getBirthday())
                .loyaltyPoints(c.getLoyaltyPoints())
                .membershipTier(c.getMembershipTier())
                .totalSpent(c.getTotalSpent())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
