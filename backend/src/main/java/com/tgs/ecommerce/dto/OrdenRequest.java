
package com.tgs.ecommerce.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OrdenRequest(
        @NotEmpty(message = "debe tener al menos un producto") @Valid List<ItemOrdenRequest> items
) {}