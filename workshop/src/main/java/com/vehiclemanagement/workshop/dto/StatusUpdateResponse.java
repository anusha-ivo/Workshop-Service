package com.vehiclemanagement.workshop.dto;



import lombok.Data;

@Data
public class StatusUpdateResponse {
    private Long bookingId;
    private String status;
    private String message;
}
