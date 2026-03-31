package com.vehiclemanagement.workshop.controller;



import com.vehiclemanagement.workshop.dto.SlotRequest;
import com.vehiclemanagement.workshop.dto.SlotResponse;
import com.vehiclemanagement.workshop.dto.StatusUpdateRequest;
import com.vehiclemanagement.workshop.dto.StatusUpdateResponse;
import com.vehiclemanagement.workshop.service.WorkshopService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workshop")
public class WorkshopController {

    private final WorkshopService workshopService;

    public WorkshopController(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    @GetMapping("/slots")
    public ResponseEntity<List<SlotResponse>> getAvailableSlots() {
        List<SlotResponse> response = workshopService.getAvailableSlots();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/slots")
    public ResponseEntity<SlotResponse> createSlot(@Valid @RequestBody SlotRequest request) {
        SlotResponse response = workshopService.createSlot(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/slots/{id}")
    public ResponseEntity<SlotResponse> updateSlot(@PathVariable Long id,
                                                   @Valid @RequestBody SlotRequest request) {
        SlotResponse response = workshopService.updateSlot(id, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{bookingId}/status")
    public ResponseEntity<StatusUpdateResponse> updateServiceStatus(@PathVariable Long bookingId,
                                                                   @Valid @RequestBody StatusUpdateRequest request) {
        StatusUpdateResponse response = workshopService.updateServiceStatus(bookingId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        String response = workshopService.healthCheck();
        return ResponseEntity.ok(response);
    }
    @PostMapping("/bookings/{bookingId}/allocate")
    public ResponseEntity<SlotResponse> allocateSlot(@PathVariable Long bookingId) {
        SlotResponse response = workshopService.allocateSlot(bookingId);
        return ResponseEntity.ok(response);
    }
}
