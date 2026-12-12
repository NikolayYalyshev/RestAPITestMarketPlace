package api.model.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ErrorOrderDto(int code,
                            String message,
                            List<Object> details) {
}
