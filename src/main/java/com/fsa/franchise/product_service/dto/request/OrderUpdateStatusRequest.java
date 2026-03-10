package com.fsa.franchise.product_service.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderUpdateStatusRequest {

    @NotNull(message = "New status is required")
    private String newStatus;
    private String reason;
}