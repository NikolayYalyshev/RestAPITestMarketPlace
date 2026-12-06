package api.model.adress;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public record AddressesResponseDto(
        List<AddressDTO> addresses) {

}
