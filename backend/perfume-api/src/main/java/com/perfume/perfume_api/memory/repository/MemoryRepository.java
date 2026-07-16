package com.perfume.perfume_api.memory.repository;

import com.perfume.perfume_api.memory.entity.Memory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemoryRepository extends JpaRepository<Memory, UUID> {

    List<Memory> findAllByUserFirebaseUidOrderByCreatedAtDesc(
            String firebaseUid
    );

    Optional<Memory> findByIdAndUserFirebaseUid(
            UUID id,
            String firebaseUid
    );
}