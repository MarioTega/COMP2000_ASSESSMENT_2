package com.example.myapplication.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.myapplication.data.entity.BookingSlotDetail;
import com.example.myapplication.data.entity.MeetingSlots;

import java.util.List;

@Dao
public interface MeetingSlotDAO {

    String BASE_SELECT =
            "SELECT m.id, m.room_id, r.room_name, r.room_capacity, r.room_type, "
                    + "m.meeting_start, m.meeting_end, m.booked_by, m.booked_by_name, "
                    + "m.status, m.reason, m.updated_at "
                    + "FROM meeting_slots m "
                    + "INNER JOIN rooms r ON r.id = m.room_id ";

    @Query("SELECT * FROM meeting_slots WHERE id = :slotId LIMIT 1")
    MeetingSlots getById(Long slotId);

    @Query("SELECT COUNT(*) FROM meeting_slots")
    int countSlots();

    @Query(BASE_SELECT + "WHERE m.status IN ('booked', 'pending', 'cancellation_pending') ORDER BY m.meeting_start ASC")
    List<BookingSlotDetail> getAllActiveSlots();

    @Query(BASE_SELECT + "WHERE (m.booked_by = :userId OR m.booked_by_name = :username) "
            + "AND m.status IN ('booked', 'cancellation_pending') ORDER BY m.meeting_start ASC")
    List<BookingSlotDetail> getCurrentBookingsForUser(String userId, String username);

    @Query(BASE_SELECT + "WHERE (m.booked_by = :userId OR m.booked_by_name = :username) "
            + "AND m.status IN ('pending', 'rejected', 'rescinded', 'booked') ORDER BY m.updated_at DESC")
    List<BookingSlotDetail> getBookingRequestsForUser(String userId, String username);

    @Query(BASE_SELECT + "WHERE m.status IN ('pending', 'rejected', 'rescinded') ORDER BY "
            + "CASE WHEN m.status = 'pending' THEN 0 ELSE 1 END, m.meeting_start ASC")
    List<BookingSlotDetail> getAllBookingRequestsForManager();

    @Query(BASE_SELECT + "WHERE (m.booked_by = :userId OR m.booked_by_name = :username) "
            + "AND m.status IN ('cancellation_pending', 'cancelled') ORDER BY m.updated_at DESC")
    List<BookingSlotDetail> getCancellationRequestsForUser(String userId, String username);

    @Query(BASE_SELECT + "WHERE m.status IN ('cancellation_pending', 'cancelled') ORDER BY "
            + "CASE WHEN m.status = 'cancellation_pending' THEN 0 ELSE 1 END, m.updated_at DESC")
    List<BookingSlotDetail> getAllCancellationRequestsForManager();

    @Query(BASE_SELECT + "WHERE (m.booked_by = :userId OR m.booked_by_name = :username) ORDER BY m.meeting_start DESC")
    List<BookingSlotDetail> getAllSlotsForUser(String userId, String username);

    @Query(BASE_SELECT + "ORDER BY m.meeting_start DESC")
    List<BookingSlotDetail> getAllSlots();

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(MeetingSlots slot);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    List<Long> insertAll(List<MeetingSlots> slots);

    @Update
    int update(MeetingSlots slot);

    @Query("DELETE FROM meeting_slots WHERE id = :slotId")
    int deleteById(Long slotId);
}
