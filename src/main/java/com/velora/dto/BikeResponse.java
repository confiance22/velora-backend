package com.velora.dto;

import com.velora.entity.Bike;
import com.velora.entity.BikeStatus;
import com.velora.entity.BikeType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record BikeResponse(Long id,
                           String name,
                           BikeType type,
                           String description,
                           BigDecimal pricePerHour,
                           BigDecimal pricePerDay,
                           List<String> colorOptions,
                           String modelUrl,
                           String imageUrl,
                           BikeStatus status,
                           Map<String, String> specs) {

    public static BikeResponse from(Bike bike) {
        return new BikeResponse(
                bike.getId(),
                bike.getName(),
                bike.getType(),
                bike.getDescription(),
                bike.getPricePerHour(),
                bike.getPricePerDay(),
                List.copyOf(bike.getColorOptions()),
                bike.getModelUrl(),
                bike.getImageUrl(),
                bike.getStatus(),
                Map.copyOf(bike.getSpecs())
        );
    }
}
