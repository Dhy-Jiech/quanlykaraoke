package com.karaoke.service.impl;

import com.karaoke.dto.request.StaffRequest;
import com.karaoke.dto.response.StaffResponse;
import com.karaoke.entity.Staff;
import com.karaoke.exception.BusinessException;
import com.karaoke.exception.ResourceNotFoundException;
import com.karaoke.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffServiceImpl {

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    public List<StaffResponse> getAll() {
        return staffRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public StaffResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public StaffResponse create(StaffRequest req) {
        if (staffRepository.existsByUsername(req.getUsername())) {
            throw new BusinessException("USERNAME_EXISTS", "Username already exists");
        }
        if (req.getPassword() == null || req.getPassword().length() < 6) {
            throw new BusinessException("INVALID_PASSWORD", "Password must be at least 6 characters");
        }

        Staff staff = Staff.builder()
                .username(req.getUsername())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .phone(req.getPhone())
                .role(req.getRole())
                .shift(req.getShift())
                .salary(req.getSalary())
                .isActive(true)
                .build();
        return toResponse(staffRepository.save(staff));
    }

    @Transactional
    public StaffResponse update(Long id, StaffRequest req) {
        Staff staff = findOrThrow(id);
        if (!staff.getUsername().equals(req.getUsername()) && staffRepository.existsByUsername(req.getUsername())) {
            throw new BusinessException("USERNAME_EXISTS", "Username already exists");
        }

        staff.setUsername(req.getUsername());
        staff.setFullName(req.getFullName());
        staff.setPhone(req.getPhone());
        staff.setRole(req.getRole());
        staff.setShift(req.getShift());
        staff.setSalary(req.getSalary());

        if (req.getPassword() != null && req.getPassword().length() >= 6) {
            staff.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        }

        return toResponse(staffRepository.save(staff));
    }

    @Transactional
    public StaffResponse toggleActive(Long id) {
        Staff staff = findOrThrow(id);
        staff.setIsActive(!staff.getIsActive());
        return toResponse(staffRepository.save(staff));
    }

    private Staff findOrThrow(Long id) {
        return staffRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Staff", id));
    }

    private StaffResponse toResponse(Staff s) {
        return StaffResponse.builder()
                .id(s.getId())
                .username(s.getUsername())
                .fullName(s.getFullName())
                .phone(s.getPhone())
                .role(s.getRole())
                .shift(s.getShift())
                .salary(s.getSalary())
                .isActive(s.getIsActive())
                .createdAt(s.getCreatedAt())
                .build();
    }
}
