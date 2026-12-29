package com.example.myapplication.data.database;

import com.example.myapplication.data.dao.MeetingSlotDAO;
import com.example.myapplication.data.dao.RoomDAO;
import com.example.myapplication.data.entity.MeetingSlots;
import com.example.myapplication.data.entity.Rooms;
import com.example.myapplication.data.entity.SlotStatus;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Seeds the 5 meeting rooms, 2 seminar rooms, and sample fixture bookings/requests
 * for TimTurn (employee), RichTheKid (employee), and DrizzyDrake (manager).
 *
 * Safe to call repeatedly: runs inside a DB transaction and inserts only when empty.
 */
public final class DatabaseSeeder {

    private static final String TIM_ID = "6b21c92aaf2167fb99c151fa";
    private static final String TIM_NAME = "TimTurn";

    private static final String RICH_ID = "6b21c9efaf2167fb99c151fc";
    private static final String RICH_NAME = "RichTheKid";

    private static final String DRAKE_ID = "6b21c99baf2167fb99c151fb";
    private static final String DRAKE_NAME = "DrizzyDrake";

    private DatabaseSeeder() {}

    public static void seedIfNeeded(LocalAppDatabase db) {
        db.runInTransaction(() -> {
            RoomDAO roomDAO = db.roomDAO();
            MeetingSlotDAO slotDAO = db.meetingSlotDAO();

            if (roomDAO.countRooms() == 0) {
                List<Rooms> rooms = Arrays.asList(
                        new Rooms("Meeting Room A", 6, "Meeting"),
                        new Rooms("Meeting Room B", 8, "Meeting"),
                        new Rooms("Meeting Room C", 4, "Meeting"),
                        new Rooms("Meeting Room D", 10, "Meeting"),
                        new Rooms("Meeting Room E", 6, "Meeting"),
                        new Rooms("Seminar Room 1", 24, "Seminar"),
                        new Rooms("Seminar Room 2", 32, "Seminar")
                );
                roomDAO.insertAll(rooms);
            }

            if (slotDAO.countSlots() == 0) {
                List<Rooms> rooms = roomDAO.getAllRooms();
                if (rooms.size() < 7) {
                    return;
                }
                ZoneId zone = ZoneId.systemDefault();
                LocalDate today = LocalDate.now(zone);
                ZonedDateTime now = ZonedDateTime.now(zone);

                Long roomA = findRoomId(rooms, "Meeting Room A");
                Long roomB = findRoomId(rooms, "Meeting Room B");
                Long roomC = findRoomId(rooms, "Meeting Room C");
                Long roomD = findRoomId(rooms, "Meeting Room D");
                Long roomE = findRoomId(rooms, "Meeting Room E");
                Long sem1 = findRoomId(rooms, "Seminar Room 1");

                List<MeetingSlots> seedSlots = new ArrayList<>();

                // Current / upcoming accepted bookings
                seedSlots.add(slot(roomA, today.plusDays(1), 10, TIM_ID, TIM_NAME,
                        SlotStatus.BOOKED, null, zone, now));
                seedSlots.add(slot(roomD, today.plusDays(1), 14, DRAKE_ID, DRAKE_NAME,
                        SlotStatus.BOOKED, null, zone, now));
                seedSlots.add(slot(sem1, today.plusDays(2), 11, RICH_ID, RICH_NAME,
                        SlotStatus.BOOKED, null, zone, now));

                // Pending booking requests awaiting manager approval
                seedSlots.add(slot(roomB, today.plusDays(1), 10, TIM_ID, TIM_NAME,
                        SlotStatus.BOOKING_REQUESTED, null, zone, now));
                seedSlots.add(slot(roomC, today.plusDays(2), 15, RICH_ID, RICH_NAME,
                        SlotStatus.BOOKING_REQUESTED, null, zone, now));

                // Cancellation request awaiting manager approval
                seedSlots.add(slot(roomE, today.plusDays(2), 10, TIM_ID, TIM_NAME,
                        SlotStatus.CANCELLATION_REQUESTED, "Key attendees unavailable", zone, now));

                // Rejected & cancelled records for history
                seedSlots.add(slot(roomB, today.plusDays(3), 13, RICH_ID, RICH_NAME,
                        SlotStatus.REJECTED, "Reserved for leadership review", zone, now));
                seedSlots.add(slot(roomC, today.minusDays(1), 11, TIM_ID, TIM_NAME,
                        SlotStatus.CANCELLED, "Meeting moved online", zone, now));

                // Past completed bookings for history
                seedSlots.add(slot(roomA, today.minusDays(2), 9, TIM_ID, TIM_NAME,
                        SlotStatus.BOOKED, null, zone, now));
                seedSlots.add(slot(roomD, today.minusDays(3), 14, RICH_ID, RICH_NAME,
                        SlotStatus.BOOKED, null, zone, now));
                seedSlots.add(slot(sem1, today.minusDays(4), 10, DRAKE_ID, DRAKE_NAME,
                        SlotStatus.BOOKED, null, zone, now));

                slotDAO.insertAll(seedSlots);
            }
        });
    }

    private static Long findRoomId(List<Rooms> rooms, String name) {
        for (Rooms room : rooms) {
            if (name.equals(room.getName())) {
                return room.getId();
            }
        }
        return rooms.get(0).getId();
    }

    private static MeetingSlots slot(
            Long roomId,
            LocalDate date,
            int startHour,
            String userId,
            String username,
            String status,
            String reason,
            ZoneId zone,
            ZonedDateTime updatedAt
    ) {
        MeetingSlots slot = new MeetingSlots();
        slot.setRoom_id(roomId);
        slot.setMeeting_start(date.atTime(startHour, 0).atZone(zone));
        slot.setMeeting_end(date.atTime(startHour + 1, 0).atZone(zone));
        slot.setBooked_by(userId);
        slot.setBooked_by_name(username);
        slot.setStatus(status);
        slot.setReason(reason);
        slot.setUpdated_at(updatedAt);
        return slot;
    }
}
