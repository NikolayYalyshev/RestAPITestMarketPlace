package api.model.adress;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PickupPointResponseDto(
        PickupPointDto pickupPoint
) {}
