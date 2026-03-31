package com.vehiclemanagement.workshop.service;

import com.vehiclemanagement.workshop.dto.SlotRequest;
import com.vehiclemanagement.workshop.dto.SlotResponse;
import com.vehiclemanagement.workshop.dto.StatusUpdateRequest;
import com.vehiclemanagement.workshop.dto.StatusUpdateResponse;
import com.vehiclemanagement.workshop.entity.SlotEntity;
import com.vehiclemanagement.workshop.exceptions.WorkshopException;
import com.vehiclemanagement.workshop.repository.WorkshopRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
@Service

public class WorkshopService {
    private final WorkshopRepository workshopRepository;

    public WorkshopService(WorkshopRepository workshopRepository) {
        this.workshopRepository = workshopRepository;
    }

    public List<SlotResponse> getAvailableSlots() {
        return workshopRepository.getAvailableSlots()
                .stream()
                .map(this::mapToSlotResponse)
                .toList();
    }
    public SlotResponse createSlot(SlotRequest request) {
        SlotEntity slotEntity = mapToSlotEntity(request);

        if (slotEntity.getAvailable() == null) {
            slotEntity.setAvailable(true);
        }

        Long generatedId = workshopRepository.createSlot(slotEntity);

        slotEntity.setId(generatedId);

        return mapToSlotResponse(slotEntity);
    }
    public SlotResponse updateSlot(Long id, SlotRequest request) {
        SlotEntity existingSlot = workshopRepository.getSlotById(id)
                .orElseThrow(() -> new WorkshopException(
                        "Slot not found with id: " + id,
                        HttpStatus.NOT_FOUND,
                        "SLOT_NOT_FOUND"
                ));

        SlotEntity updatedSlot = mapToSlotEntity(request);
        updatedSlot.setId(id);

        if (updatedSlot.getAvailable() == null) {
            updatedSlot.setAvailable(existingSlot.getAvailable());
        }

        updatedSlot.setAssignedBookingId(existingSlot.getAssignedBookingId());

        int rowsAffected = workshopRepository.updateSlot(id, updatedSlot);

        if (rowsAffected == 0) {
            throw new WorkshopException(
                    "Failed to update slot with id: " + id,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "SLOT_UPDATE_FAILED"
            );
        }

        return mapToSlotResponse(updatedSlot);
    }
    public StatusUpdateResponse updateServiceStatus(Long bookingId, StatusUpdateRequest request) {
        validateStatusUpdateRequest(request);

        workshopRepository.getSlotByBookingId(bookingId)
                .orElseThrow(() -> new WorkshopException(
                        "No slot found for booking id: " + bookingId,
                        HttpStatus.NOT_FOUND,
                        "BOOKING_SLOT_NOT_FOUND"
                ));

        StatusUpdateResponse response = new StatusUpdateResponse();
        response.setBookingId(bookingId);
        response.setStatus(request.getStatus());
        response.setMessage("Service status updated successfully");

        return response;
    }
    public String healthCheck() {
        Integer health = workshopRepository.healthCheck();

        if (health == null || health != 1) {
            throw new WorkshopException(
                    "Workshop service is unhealthy",
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "WORKSHOP_UNHEALTHY"
            );
        }

        return "Workshop service is up and running";
    }
    public SlotResponse allocateSlot(Long bookingId) {
        SlotEntity slot = workshopRepository.getFirstAvailableSlot()
                .orElseThrow(() -> new WorkshopException(
                        "No available slot found",
                        HttpStatus.NOT_FOUND,
                        "NO_AVAILABLE_SLOT"
                ));

        int rowsAffected = workshopRepository.assignBookingToSlot(bookingId, slot.getId());

        if (rowsAffected == 0) {
            throw new WorkshopException(
                    "Failed to assign slot for booking id: " + bookingId,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "SLOT_ASSIGN_FAILED"
            );
        }

        slot.setAssignedBookingId(bookingId);
        slot.setAvailable(false);

        return mapToSlotResponse(slot);
    }
    private SlotEntity mapToSlotEntity(SlotRequest request) {
        SlotEntity entity = new SlotEntity();
        entity.setDate(request.getDate());
        entity.setTime(request.getTime());
        entity.setAvailable(request.getAvailable());
       // entity.setAssignedBookingId(request.getAssignedBookingId());
        return entity;
    }
    private SlotResponse mapToSlotResponse(SlotEntity entity) {
        SlotResponse response = new SlotResponse();
        response.setId(entity.getId());
        response.setDate(entity.getDate());
        response.setTime(entity.getTime());
        response.setAvailable(entity.getAvailable());
        response.setAssignedBookingId(entity.getAssignedBookingId());
        return response;
    }
    private void validateStatusUpdateRequest(StatusUpdateRequest request) {
        if (request == null) {
            throw new WorkshopException(
                    "Status update request cannot be null",
                    HttpStatus.BAD_REQUEST,
                    "INVALID_STATUS_REQUEST"
            );
        }

        if (request.getStatus() == null || request.getStatus().isBlank()) {
            throw new WorkshopException(
                    "Status is required",
                    HttpStatus.BAD_REQUEST,
                    "STATUS_REQUIRED"
            );
        }

        if (!isValidStatus(request.getStatus())) {
            throw new WorkshopException(
                    "Invalid status. Allowed values: IN_PROGRESS, COMPLETED",
                    HttpStatus.BAD_REQUEST,
                    "INVALID_STATUS"
            );
        }
    }
    private boolean isValidStatus(String status) {
        return "IN_PROGRESS".equals(status) || "COMPLETED".equals(status);
    }

}
