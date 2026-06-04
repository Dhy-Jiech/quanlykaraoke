package com.karaoke.repository;

import com.karaoke.entity.Equipment;
import com.karaoke.entity.Equipment.EquipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByRoomId(Long roomId);

    List<Equipment> findByStatus(EquipmentStatus status);

    List<Equipment> findByStatusNot(EquipmentStatus status);
}
