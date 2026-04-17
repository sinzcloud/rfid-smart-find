package com.rfid.service;

import com.rfid.entity.ProductBinding;
import com.rfid.persistence.entity.ProductBindingEntity;
import com.rfid.persistence.entity.ProductEntity;
import com.rfid.persistence.entity.RfidTagEntity;
import com.rfid.persistence.entity.StationEntity;
import com.rfid.repository.ProductBindingRepository;
import com.rfid.repository.ProductRepository;
import com.rfid.repository.RfidTagRepository;
import com.rfid.repository.StationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BindingService {

    private final ProductRepository productRepository;
    private final RfidTagRepository tagRepository;
    private final StationRepository stationRepository;
    private final ProductBindingRepository bindingRepository;

    public BindingService(ProductRepository productRepository,
                          RfidTagRepository tagRepository,
                          StationRepository stationRepository,
                          ProductBindingRepository bindingRepository) {
        this.productRepository = productRepository;
        this.tagRepository = tagRepository;
        this.stationRepository = stationRepository;
        this.bindingRepository = bindingRepository;
    }

    @Transactional
    public ProductBinding upsert(String productCode, String epc, String stationId) {
        String normalizedProductCode = normalize(productCode);
        String normalizedEpc = normalize(epc);
        String normalizedStationId = normalize(stationId);

        ProductEntity product = productRepository.findByProductCode(normalizedProductCode)
                .orElseGet(() -> {
                    ProductEntity created = new ProductEntity();
                    created.setProductCode(normalizedProductCode);
                    return productRepository.save(created);
                });

        StationEntity station = getOrCreateStation(normalizedStationId);

        RfidTagEntity tag = tagRepository.findByEpc(normalizedEpc)
                .orElseGet(() -> {
                    RfidTagEntity created = new RfidTagEntity();
                    created.setEpc(normalizedEpc);
                    return created;
                });
        tag.setStation(station);
        tag = tagRepository.save(tag);

        ProductBindingEntity binding = bindingRepository.findByProduct(product)
                .orElseGet(() -> {
                    ProductBindingEntity created = new ProductBindingEntity();
                    created.setProduct(product);
                    return created;
                });

        bindingRepository.findByTag(tag).ifPresent(existing -> {
            if (binding.getId() == null || !existing.getId().equals(binding.getId())) {
                bindingRepository.delete(existing);
            }
        });

        binding.setTag(tag);
        binding.setStation(station);
        binding.setUpdatedAt(System.currentTimeMillis());
        ProductBindingEntity saved = bindingRepository.save(binding);

        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public ProductBinding getByProductCode(String productCode) {
        String normalizedProductCode = normalize(productCode);
        ProductEntity product = productRepository.findByProductCode(normalizedProductCode).orElse(null);
        if (product == null) {
            return null;
        }
        return bindingRepository.findByProduct(product).map(this::toDto).orElse(null);
    }

    @Transactional
    public ProductBinding pickupByProductCode(String productCode) {
        String normalizedProductCode = normalize(productCode);
        ProductEntity product = productRepository.findByProductCode(normalizedProductCode).orElse(null);
        if (product == null) {
            return null;
        }

        ProductBindingEntity binding = bindingRepository.findByProduct(product).orElse(null);
        if (binding == null) {
            return null;
        }

        ProductBinding removed = toDto(binding);
        bindingRepository.delete(binding);
        productRepository.delete(product);
        return removed;
    }

    private ProductBinding toDto(ProductBindingEntity entity) {
        return new ProductBinding(
                entity.getProduct().getProductCode(),
                entity.getTag().getEpc(),
                entity.getStation().getStationId(),
                entity.getUpdatedAt()
        );
    }

    private StationEntity getOrCreateStation(String stationId) {
        StationEntity station = stationRepository.findByStationId(stationId).orElse(null);
        if (station == null) {
            station = new StationEntity();
            station.setStationId(stationId);
            station.setLabel("基站 " + stationId);
            station.setX(null);
            station.setY(null);
        } else if (station.getLabel() == null || station.getLabel().trim().isEmpty()) {
            station.setLabel("基站 " + stationId);
        }
        return stationRepository.save(station);
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }
}
