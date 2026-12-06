package api.model.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DeliveryInfoDto(String recipientName,
                              String phone,
                              String city,
                              String street,
                              String building,
                              String apartment,
                              String postalCode,
                              String addressLine,
                              String pickupCode,
                              String pickupAddress,
                              String workHours) {
}
