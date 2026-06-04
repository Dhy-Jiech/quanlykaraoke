package com.karaoke.service.impl;

import com.karaoke.dto.request.RoomRequest;
import com.karaoke.dto.response.RoomResponse;
import com.karaoke.entity.Booking;
import com.karaoke.entity.Room;
import com.karaoke.exception.BusinessException;
import com.karaoke.exception.ResourceNotFoundException;
import com.karaoke.repository.BookingRepository;
import com.karaoke.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public RoomResponse getById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        return toResponse(room);
    }

    public List<RoomResponse> getAvailableRooms() {
        return roomRepository.findAvailableRooms().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public RoomResponse create(RoomRequest request) {
        Room room = Room.builder()
                .name(request.getName())
                .type(request.getType())
                .capacity(request.getCapacity())
                .hourlyRate(request.getHourlyRate())
                .status(Room.RoomStatus.AVAILABLE)
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .build();
        return toResponse(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse update(Long id, RoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        room.setName(request.getName());
        room.setType(request.getType());
        room.setCapacity(request.getCapacity());
        room.setHourlyRate(request.getHourlyRate());
        room.setDescription(request.getDescription());
        room.setImageUrl(request.getImageUrl());
        return toResponse(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse updateStatus(Long id, Room.RoomStatus newStatus) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        if (newStatus == Room.RoomStatus.AVAILABLE) {
            Optional<Booking> active = bookingRepository.findActiveByRoomId(id);
            if (active.isPresent()) {
                throw new BusinessException("Cannot set room to AVAILABLE while booking is ACTIVE");
            }
        }
        room.setStatus(newStatus);
        return toResponse(roomRepository.save(room));
    }

    private RoomResponse toResponse(Room room) {
        RoomResponse resp = RoomResponse.builder()
                .id(room.getId())
                .name(room.getName())
                .type(room.getType())
                .capacity(room.getCapacity())
                .hourlyRate(room.getHourlyRate())
                .status(room.getStatus())
                .description(room.getDescription())
                .imageUrl(room.getImageUrl())
                .createdAt(room.getCreatedAt())
                .build();

        bookingRepository.findActiveByRoomId(room.getId()).ifPresent(b -> {
            resp.setActiveBookingId(b.getId());
            resp.setBookingStartTime(b.getStartTime());
            resp.setBookingEndTime(b.getEndTime());
            if (b.getCustomer() != null) {
                resp.setCurrentCustomerName(b.getCustomer().getFullName());
            }
        });
        return resp;
    }
}
