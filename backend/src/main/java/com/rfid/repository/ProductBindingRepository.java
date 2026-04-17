package com.rfid.repository;

import com.rfid.persistence.entity.ProductBindingEntity;
import com.rfid.persistence.entity.ProductEntity;
import com.rfid.persistence.entity.RfidTagEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductBindingRepository extends JpaRepository<ProductBindingEntity, Long> {

    Optional<ProductBindingEntity> findByProduct(ProductEntity product);

    Optional<ProductBindingEntity> findByTag(RfidTagEntity tag);
}
