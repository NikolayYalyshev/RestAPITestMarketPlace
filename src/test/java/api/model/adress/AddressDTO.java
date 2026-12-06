package api.model.adress;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AddressDTO(String id,
                         String userId,
                         String title,
                         String city,
                         String street,
                         String building,
                         String apartment,
                         String recipientName,
                         String phone,
                         boolean isDefault,
                         String createdAt) {
}
