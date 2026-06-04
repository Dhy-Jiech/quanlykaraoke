package com.karaoke.repository;

import com.karaoke.entity.Room;
import com.karaoke.entity.Room.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByStatus(RoomStatus status);

    List<Room> findByStatusNot(RoomStatus status);

    @Query("SELECT r FROM Room r WHERE r.status = 'AVAILABLE' ORDER BY r.type, r.name")
    List<Room> findAvailableRooms();

    long countByStatus(RoomStatus status);
}
