package kg.nurtelekom.qacloud.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record ClientResponse(
        @Schema(example = "1")
        Long id,

        @Schema(example = "billing-service", description = "Специальный ID клиента")
        String clientSystemId,

        @Schema(example = "Billing Service O!", description = "Наименование клиента")
        String name
) {
}
