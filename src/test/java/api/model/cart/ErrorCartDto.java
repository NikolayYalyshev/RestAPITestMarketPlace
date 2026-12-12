package api.model.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ErrorCartDto(int code,
                           String message,
                           List<Object> details) {
}
