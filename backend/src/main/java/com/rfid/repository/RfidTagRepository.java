package com.rfid.repository;

import com.rfid.persistence.entity.RfidTagEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RfidTagRepository extends JpaRepository<RfidTagEntity, Long> {

    Optional<RfidTagEntity> findByEpc(String epc);
}
