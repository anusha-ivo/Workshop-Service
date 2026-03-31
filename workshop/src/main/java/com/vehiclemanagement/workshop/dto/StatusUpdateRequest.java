package com.vehiclemanagement.workshop.dto;



import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class StatusUpdateRequest {
    @NotNull(message = "status is required")
    @Pattern(regexp = "IN_PROGRESS|COMPLETED")
    private String status;

}
