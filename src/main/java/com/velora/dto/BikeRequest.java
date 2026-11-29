package com.velora.dto;

import com.velora.entity.BikeStatus;
import com.velora.entity.BikeType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record BikeRequest(
        @NotBlank @Size(max = 120) String name,

        @NotNull BikeType type,

        @Size(max = 2000) String description,

        @NotNull @DecimalMin(value = "0.01") BigDecimal pricePerHour,

        @NotNull @DecimalMin(value = "0.01") BigDecimal pricePerDay,

        @NotEmpty @Size(max = 12) List<@NotBlank @Size(max = 60) String> colorOptions,

        @Size(max = 500) String modelUrl,

        @Size(max = 500) String imageUrl,

        BikeStatus status,

        @NotNull @Size(max = 40) Map<@Size(max = 60) String, @Size(max = 500) String> specs
) {
}
