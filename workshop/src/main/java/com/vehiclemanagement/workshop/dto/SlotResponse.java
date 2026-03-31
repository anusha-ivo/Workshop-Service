package com.vehiclemanagement.workshop.dto;


import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class SlotResponse {
    private Long id;
    private LocalDate date;
    private LocalTime time;
    private Boolean available;
    private Long assignedBookingId;
}
