package api.model.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductWithParamResponseDto(List<CatalogDto> products,
                                          String nextPageToken,
                                          Integer totalCount) {
}
