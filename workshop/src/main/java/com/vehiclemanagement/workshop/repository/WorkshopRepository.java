package com.vehiclemanagement.workshop.repository;



import com.vehiclemanagement.workshop.config.SqlProvider;
import com.vehiclemanagement.workshop.entity.SlotEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class WorkshopRepository {

    private final JdbcTemplate jdbcTemplate;
    private final SqlProvider sqlProvider;

    public WorkshopRepository(JdbcTemplate jdbcTemplate, SqlProvider sqlProvider) {
        this.jdbcTemplate = jdbcTemplate;
        this.sqlProvider = sqlProvider;
    }

    private final RowMapper<SlotEntity> slotRowMapper = (rs, rowNum) -> {
        SlotEntity slot = new SlotEntity();
        slot.setId(rs.getLong("id"));
        slot.setDate(rs.getDate("date").toLocalDate());
        slot.setTime(rs.getTime("time").toLocalTime());
        slot.setAvailable(rs.getBoolean("available"));

        Long bookingId = rs.getObject("assigned_booking_id", Long.class);
        slot.setAssignedBookingId(bookingId);

        return slot;
    };

    public List<SlotEntity> getAvailableSlots() {
        String sql = sqlProvider.getQuery("slot.getAvailable");
        return jdbcTemplate.query(sql, slotRowMapper);
    }

    public Long createSlot(SlotEntity slot) {
        String sql = sqlProvider.getQuery("slot.create");

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                slot.getDate(),
                slot.getTime(),
                slot.getAvailable(),
                slot.getAssignedBookingId()
        );
    }

    public Optional<SlotEntity> getSlotById(Long id) {
        String sql = sqlProvider.getQuery("slot.getById");
        List<SlotEntity> slots = jdbcTemplate.query(sql, slotRowMapper, id);
        return slots.stream().findFirst();
    }

    public int updateSlot(Long id, SlotEntity slot) {
        String sql = sqlProvider.getQuery("slot.update");

        return jdbcTemplate.update(
                sql,
                slot.getDate(),
                slot.getTime(),
                slot.getAvailable(),
                slot.getAssignedBookingId(),
                id
        );
    }

    public int assignSlot(Long slotId, Long bookingId) {
        String sql = sqlProvider.getQuery("slot.assignBooking");
        return jdbcTemplate.update(sql, bookingId, slotId);
    }

    public Optional<SlotEntity> getSlotByBookingId(Long bookingId) {
        String sql = sqlProvider.getQuery("slot.getByBookingId");
        List<SlotEntity> slots = jdbcTemplate.query(sql, slotRowMapper, bookingId);
        return slots.stream().findFirst();
    }

    public Integer healthCheck() {
        String sql = sqlProvider.getQuery("workshop.health");
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
    public Optional<SlotEntity> getFirstAvailableSlot() {
        String sql = sqlProvider.getQuery("slot.getFirstAvailable");
        List<SlotEntity> slots = jdbcTemplate.query(sql, slotRowMapper);
        return slots.stream().findFirst();
    }

    public int assignBookingToSlot(Long bookingId, Long slotId) {
        String sql = sqlProvider.getQuery("slot.assignBooking");
        return jdbcTemplate.update(sql, bookingId, slotId);
    }
}
