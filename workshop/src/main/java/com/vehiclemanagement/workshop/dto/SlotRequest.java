package com.vehiclemanagement.workshop.dto;



import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class SlotRequest {



        @NotNull(message = "Date is required")
        private LocalDate date;

        @NotNull(message = "Time is required")
        private LocalTime time;

        private Boolean available;
    }

