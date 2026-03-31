package com.vehiclemanagement.workshop.entity;



import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class SlotEntity {
    private Long id;
    private LocalDate date;
    private LocalTime time;
    private Boolean available;
    private Long assignedBookingId;
}
