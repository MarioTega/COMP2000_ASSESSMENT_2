package com.example.myapplication.data.repositories;

import android.content.Context;

import com.example.myapplication.data.dao.MeetingSlotDAO;
import com.example.myapplication.data.dao.RoomDAO;
import com.example.myapplication.data.database.DatabaseSeeder;
import com.example.myapplication.data.database.LocalAppDatabase;
import com.example.myapplication.data.database.LocalDatabaseProvider;
import com.example.myapplication.data.entity.AuthSession;
import com.example.myapplication.data.entity.BookingSlotDetail;
import com.example.myapplication.data.entity.MeetingSlots;
import com.example.myapplication.data.entity.Rooms;
import com.example.myapplication.data.entity.SlotStatus;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

/**
 * Repository encapsulating all room and booking/request state transitions.
 * All DB work runs on {@link LocalDatabaseProvider#executor()} and callbacks
 * are delivered on the main thread. Role permissions and overlap constraints
 * are enforced here regardless of caller.
 */
public class BookingRepository {

    public static final int MIN_ADVANCE_HOURS = 2;

    public static final class ActionResult {
        public final boolean success;
        public final String message;

        public ActionResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    public static final class RoomAvailability {
        public final Rooms room;
        public final String status;
        public final Long activeSlotId;
        public final String bookedByName;
        public final String bookedById;

        public RoomAvailability(
                Rooms room,
                String status,
                Long activeSlotId,
                String bookedByName,
                String bookedById
        ) {
            this.room = room;
            this.status = status;
            this.activeSlotId = activeSlotId;
            this.bookedByName = bookedByName;
            this.bookedById = bookedById;
        }
    }

    private final LocalAppDatabase db;
    private final RoomDAO roomDAO;
    private final MeetingSlotDAO slotDAO;
    private final ExecutorService executor;

    public BookingRepository(Context context) {
        this.db = LocalDatabaseProvider.getInstance(context);
        this.roomDAO = db.roomDAO();
        this.slotDAO = db.meetingSlotDAO();
        this.executor = LocalDatabaseProvider.executor();
    }

    // ------------------------------------------------------------------
    // Queries
    // ------------------------------------------------------------------

    /**
     * Employees receive only available rooms for [start, end).
     * Managers receive every room with its current status and booker details.
     */
    public void getRoomsForTimeWindow(
            AuthSession session,
            ZonedDateTime start,
            ZonedDateTime end,
            Consumer<List<RoomAvailability>> onResult
    ) {
        executor.execute(() -> {
            DatabaseSeeder.seedIfNeeded(db);
            List<Rooms> allRooms = roomDAO.getAllRooms();
            List<BookingSlotDetail> activeSlots = slotDAO.getAllActiveSlots();
            List<RoomAvailability> results = new ArrayList<>();

            for (Rooms room : allRooms) {
                BookingSlotDetail conflict = findHighestPriorityOverlap(
                        activeSlots, room.getId(), start, end);

                if (conflict == null) {
                    results.add(new RoomAvailability(
                            room, SlotStatus.AVAILABLE, null, null, null));
                } else if (session != null && session.isManager()) {
                    results.add(new RoomAvailability(
                            room,
                            conflict.status,
                            conflict.id,
                            conflict.booked_by_name,
                            conflict.booked_by));
                }
            }
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(results));
        });
    }

    /** Current/upcoming confirmed bookings for the logged-in user. */
    public void getCurrentBookings(
            AuthSession session,
            Consumer<List<BookingSlotDetail>> onResult
    ) {
        executor.execute(() -> {
            DatabaseSeeder.seedIfNeeded(db);
            ZonedDateTime now = ZonedDateTime.now();
            List<BookingSlotDetail> all = slotDAO.getCurrentBookingsForUser(
                    safe(session.getUser_id()), safe(session.getUsername()));
            List<BookingSlotDetail> upcoming = new ArrayList<>();
            for (BookingSlotDetail item : all) {
                if (item.meeting_end != null && item.meeting_end.isAfter(now)) {
                    upcoming.add(item);
                }
            }
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(upcoming));
        });
    }

    /**
     * Employees see their own booking requests (pending, rejected, rescinded, approved/booked).
     * Managers see all employee booking requests (pending first).
     */
    public void getBookingRequests(
            AuthSession session,
            Consumer<List<BookingSlotDetail>> onResult
    ) {
        executor.execute(() -> {
            DatabaseSeeder.seedIfNeeded(db);
            List<BookingSlotDetail> items;
            if (session.isManager()) {
                items = slotDAO.getAllBookingRequestsForManager();
            } else {
                items = slotDAO.getBookingRequestsForUser(
                        safe(session.getUser_id()), safe(session.getUsername()));
            }
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(items));
        });
    }

    /**
     * Employees see their own cancellation requests.
     * Managers see all cancellation requests (pending first).
     */
    public void getCancellationRequests(
            AuthSession session,
            Consumer<List<BookingSlotDetail>> onResult
    ) {
        executor.execute(() -> {
            DatabaseSeeder.seedIfNeeded(db);
            List<BookingSlotDetail> items;
            if (session.isManager()) {
                items = slotDAO.getAllCancellationRequestsForManager();
            } else {
                items = slotDAO.getCancellationRequestsForUser(
                        safe(session.getUser_id()), safe(session.getUsername()));
            }
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(items));
        });
    }

    /**
     * Employees see their own past bookings and finished requests.
     * Managers see full booking history across all users (including who booked each slot).
     */
    public void getHistory(
            AuthSession session,
            Consumer<List<BookingSlotDetail>> onResult
    ) {
        executor.execute(() -> {
            DatabaseSeeder.seedIfNeeded(db);
            ZonedDateTime now = ZonedDateTime.now();
            List<BookingSlotDetail> source = session.isManager()
                    ? slotDAO.getAllSlots()
                    : slotDAO.getAllSlotsForUser(
                            safe(session.getUser_id()), safe(session.getUsername()));

            List<BookingSlotDetail> history = new ArrayList<>();
            for (BookingSlotDetail item : source) {
                boolean ended = item.meeting_end != null && !item.meeting_end.isAfter(now);
                boolean terminal = SlotStatus.CANCELLED.equals(item.status)
                        || SlotStatus.REJECTED.equals(item.status)
                        || SlotStatus.RESCINDED.equals(item.status);
                if (ended || terminal) {
                    history.add(item);
                }
            }
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(history));
        });
    }

    // ------------------------------------------------------------------
    // Create / State transitions
    // ------------------------------------------------------------------

    /**
     * Employees submit a pending booking request.
     * Managers create a confirmed booking directly (no request step).
     */
    public void submitBookingOrRequest(
            AuthSession session,
            Long roomId,
            ZonedDateTime start,
            ZonedDateTime end,
            Consumer<ActionResult> onResult
    ) {
        executor.execute(() -> {
            DatabaseSeeder.seedIfNeeded(db);
            ActionResult result = runBookingTransaction(session, roomId, start, end);
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(result));
        });
    }

    private ActionResult runBookingTransaction(
            AuthSession session,
            Long roomId,
            ZonedDateTime start,
            ZonedDateTime end
    ) {
        if (session == null) {
            return new ActionResult(false, "Session expired. Please sign in again.");
        }
        if (start == null || end == null || !start.isBefore(end)) {
            return new ActionResult(false, "Invalid booking time range.");
        }
        if (start.isBefore(ZonedDateTime.now().plusHours(MIN_ADVANCE_HOURS))) {
            return new ActionResult(false,
                    "Bookings must be made at least " + MIN_ADVANCE_HOURS + " hours in advance.");
        }

        final ActionResult[] holder = new ActionResult[1];
        db.runInTransaction(() -> {
            List<BookingSlotDetail> active = slotDAO.getAllActiveSlots();
            for (BookingSlotDetail existing : active) {
                if (!Objects.equals(existing.room_id, roomId)
                        || !overlaps(existing.meeting_start, existing.meeting_end, start, end)) {
                    continue;
                }
                if (session.isManager()) {
                    if (SlotStatus.isConfirmedBooking(existing.status)) {
                        holder[0] = new ActionResult(false,
                                "Room is already booked for that time. Cancel it first to rebook.");
                        return;
                    }
                } else if (SlotStatus.blocksAvailability(existing.status)) {
                    holder[0] = new ActionResult(false,
                            "This slot is no longer available.");
                    return;
                }
            }

            MeetingSlots slot = new MeetingSlots();
            slot.setRoom_id(roomId);
            slot.setMeeting_start(start);
            slot.setMeeting_end(end);
            slot.setBooked_by(session.getUser_id());
            slot.setBooked_by_name(session.getUsername());
            slot.setStatus(session.isManager()
                    ? SlotStatus.BOOKED
                    : SlotStatus.BOOKING_REQUESTED);
            slot.setUpdated_at(ZonedDateTime.now());
            slotDAO.insert(slot);

            holder[0] = session.isManager()
                    ? new ActionResult(true, "Room booked successfully.")
                    : new ActionResult(true, "Booking request submitted.\nNow pending approval.");
        });
        return holder[0];
    }

    /** Employee rescinds their own pending booking request. */
    public void rescindBookingRequest(
            AuthSession session,
            Long slotId,
            Consumer<ActionResult> onResult
    ) {
        executor.execute(() -> {
            ActionResult result = updateSlotStatus(session, slotId, slot -> {
                if (!isOwner(session, slot)) {
                    return new ActionResult(false, "You can only rescind your own requests.");
                }
                if (!SlotStatus.BOOKING_REQUESTED.equals(slot.getStatus())) {
                    return new ActionResult(false, "Only pending requests can be rescinded.");
                }
                slot.setStatus(SlotStatus.RESCINDED);
                slot.setReason("Rescinded by employee");
                slot.setUpdated_at(ZonedDateTime.now());
                slotDAO.update(slot);
                return new ActionResult(true, "Booking request rescinded.");
            });
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(result));
        });
    }

    /** Employee requests cancellation of their own accepted booking (requires approval). */
    public void requestCancellation(
            AuthSession session,
            Long slotId,
            String reason,
            Consumer<ActionResult> onResult
    ) {
        executor.execute(() -> {
            ActionResult result = updateSlotStatus(session, slotId, slot -> {
                if (!isOwner(session, slot)) {
                    return new ActionResult(false, "You can only cancel your own bookings.");
                }
                if (!SlotStatus.BOOKED.equals(slot.getStatus())) {
                    return new ActionResult(false, "Only active bookings can request cancellation.");
                }
                if (slot.getMeeting_start() != null
                        && slot.getMeeting_start().isBefore(
                                ZonedDateTime.now().plusHours(MIN_ADVANCE_HOURS))) {
                    return new ActionResult(false,
                            "Cancellations must be requested at least "
                                    + MIN_ADVANCE_HOURS + " hours in advance.");
                }
                slot.setStatus(SlotStatus.CANCELLATION_REQUESTED);
                slot.setReason(reason == null || reason.trim().isEmpty()
                        ? "No reason provided"
                        : reason.trim());
                slot.setUpdated_at(ZonedDateTime.now());
                slotDAO.update(slot);
                return new ActionResult(true,
                        "Cancellation request submitted.\nNow pending approval.");
            });
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(result));
        });
    }

    /** Employee withdraws a pending cancellation request, restoring the booking. */
    public void withdrawCancellationRequest(
            AuthSession session,
            Long slotId,
            Consumer<ActionResult> onResult
    ) {
        executor.execute(() -> {
            ActionResult result = updateSlotStatus(session, slotId, slot -> {
                if (!isOwner(session, slot)) {
                    return new ActionResult(false, "You can only withdraw your own requests.");
                }
                if (!SlotStatus.CANCELLATION_REQUESTED.equals(slot.getStatus())) {
                    return new ActionResult(false, "Only pending cancellation requests can be withdrawn.");
                }
                slot.setStatus(SlotStatus.BOOKED);
                slot.setReason(null);
                slot.setUpdated_at(ZonedDateTime.now());
                slotDAO.update(slot);
                return new ActionResult(true, "Cancellation request withdrawn. Booking kept.");
            });
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(result));
        });
    }

    /** Manager approves a pending booking request, promoting it to a confirmed booking. */
    public void approveBookingRequest(
            AuthSession session,
            Long slotId,
            Consumer<ActionResult> onResult
    ) {
        executor.execute(() -> {
            if (!session.isManager()) {
                LocalDatabaseProvider.runOnMain(() ->
                        onResult.accept(new ActionResult(false, "Manager access required.")));
                return;
            }
            ActionResult result = updateSlotStatus(session, slotId, slot -> {
                if (!SlotStatus.BOOKING_REQUESTED.equals(slot.getStatus())) {
                    return new ActionResult(false, "Only pending requests can be approved.");
                }
                List<BookingSlotDetail> active = slotDAO.getAllActiveSlots();
                for (BookingSlotDetail existing : active) {
                    if (Objects.equals(existing.id, slot.getId())
                            || !Objects.equals(existing.room_id, slot.getRoom_id())) {
                        continue;
                    }
                    if (SlotStatus.isConfirmedBooking(existing.status)
                            && overlaps(existing.meeting_start, existing.meeting_end,
                                    slot.getMeeting_start(), slot.getMeeting_end())) {
                        return new ActionResult(false,
                                "Clash detected: room is already booked for this time.");
                    }
                }
                slot.setStatus(SlotStatus.BOOKED);
                slot.setReason(null);
                slot.setUpdated_at(ZonedDateTime.now());
                slotDAO.update(slot);
                return new ActionResult(true, "Booking request approved.");
            });
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(result));
        });
    }

    /** Manager rejects a pending booking request. */
    public void rejectBookingRequest(
            AuthSession session,
            Long slotId,
            String reason,
            Consumer<ActionResult> onResult
    ) {
        executor.execute(() -> {
            if (!session.isManager()) {
                LocalDatabaseProvider.runOnMain(() ->
                        onResult.accept(new ActionResult(false, "Manager access required.")));
                return;
            }
            ActionResult result = updateSlotStatus(session, slotId, slot -> {
                if (!SlotStatus.BOOKING_REQUESTED.equals(slot.getStatus())) {
                    return new ActionResult(false, "Only pending requests can be rejected.");
                }
                slot.setStatus(SlotStatus.REJECTED);
                slot.setReason(reason == null || reason.trim().isEmpty()
                        ? "Rejected by manager"
                        : reason.trim());
                slot.setUpdated_at(ZonedDateTime.now());
                slotDAO.update(slot);
                return new ActionResult(true, "Booking request rejected.");
            });
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(result));
        });
    }

    /** Manager approves a cancellation request, cancelling the booking. */
    public void approveCancellationRequest(
            AuthSession session,
            Long slotId,
            Consumer<ActionResult> onResult
    ) {
        executor.execute(() -> {
            if (!session.isManager()) {
                LocalDatabaseProvider.runOnMain(() ->
                        onResult.accept(new ActionResult(false, "Manager access required.")));
                return;
            }
            ActionResult result = updateSlotStatus(session, slotId, slot -> {
                if (!SlotStatus.CANCELLATION_REQUESTED.equals(slot.getStatus())) {
                    return new ActionResult(false, "No pending cancellation request found.");
                }
                slot.setStatus(SlotStatus.CANCELLED);
                slot.setUpdated_at(ZonedDateTime.now());
                slotDAO.update(slot);
                return new ActionResult(true, "Cancellation approved. Room is now available.");
            });
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(result));
        });
    }

    /** Manager declines a cancellation request, keeping the booking active. */
    public void rejectCancellationRequest(
            AuthSession session,
            Long slotId,
            Consumer<ActionResult> onResult
    ) {
        executor.execute(() -> {
            if (!session.isManager()) {
                LocalDatabaseProvider.runOnMain(() ->
                        onResult.accept(new ActionResult(false, "Manager access required.")));
                return;
            }
            ActionResult result = updateSlotStatus(session, slotId, slot -> {
                if (!SlotStatus.CANCELLATION_REQUESTED.equals(slot.getStatus())) {
                    return new ActionResult(false, "No pending cancellation request found.");
                }
                slot.setStatus(SlotStatus.BOOKED);
                slot.setReason(null);
                slot.setUpdated_at(ZonedDateTime.now());
                slotDAO.update(slot);
                return new ActionResult(true, "Cancellation request declined. Booking kept.");
            });
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(result));
        });
    }

    /** Manager cancels any active booking directly without an approval step. */
    public void cancelBookingDirectly(
            AuthSession session,
            Long slotId,
            String reason,
            Consumer<ActionResult> onResult
    ) {
        executor.execute(() -> {
            if (!session.isManager()) {
                LocalDatabaseProvider.runOnMain(() ->
                        onResult.accept(new ActionResult(false, "Manager access required.")));
                return;
            }
            ActionResult result = updateSlotStatus(session, slotId, slot -> {
                if (!SlotStatus.isConfirmedBooking(slot.getStatus())) {
                    return new ActionResult(false, "Only active bookings can be cancelled.");
                }
                slot.setStatus(SlotStatus.CANCELLED);
                slot.setReason(reason == null || reason.trim().isEmpty()
                        ? "Cancelled by manager"
                        : reason.trim());
                slot.setUpdated_at(ZonedDateTime.now());
                slotDAO.update(slot);
                return new ActionResult(true, "Booking cancelled.");
            });
            LocalDatabaseProvider.runOnMain(() -> onResult.accept(result));
        });
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private interface SlotMutator {
        ActionResult mutate(MeetingSlots slot);
    }

    private ActionResult updateSlotStatus(AuthSession session, Long slotId, SlotMutator mutator) {
        if (session == null) {
            return new ActionResult(false, "Session expired. Please sign in again.");
        }
        final ActionResult[] holder = new ActionResult[1];
        db.runInTransaction(() -> {
            MeetingSlots slot = slotDAO.getById(slotId);
            if (slot == null) {
                holder[0] = new ActionResult(false, "Booking record not found.");
                return;
            }
            holder[0] = mutator.mutate(slot);
        });
        return holder[0];
    }

    private static boolean isOwner(AuthSession session, MeetingSlots slot) {
        return Objects.equals(session.getUser_id(), slot.getBooked_by())
                || (session.getUsername() != null
                        && session.getUsername().equals(slot.getBooked_by_name()));
    }

    private static boolean overlaps(
            ZonedDateTime startA,
            ZonedDateTime endA,
            ZonedDateTime startB,
            ZonedDateTime endB
    ) {
        if (startA == null || endA == null || startB == null || endB == null) {
            return false;
        }
        return startA.isBefore(endB) && endA.isAfter(startB);
    }

    private static BookingSlotDetail findHighestPriorityOverlap(
            List<BookingSlotDetail> activeSlots,
            Long roomId,
            ZonedDateTime start,
            ZonedDateTime end
    ) {
        BookingSlotDetail best = null;
        for (BookingSlotDetail slot : activeSlots) {
            if (!Objects.equals(slot.room_id, roomId)
                    || !overlaps(slot.meeting_start, slot.meeting_end, start, end)) {
                continue;
            }
            if (best == null || priority(slot.status) > priority(best.status)) {
                best = slot;
            }
        }
        return best;
    }

    private static int priority(String status) {
        if (SlotStatus.BOOKED.equals(status)) return 3;
        if (SlotStatus.CANCELLATION_REQUESTED.equals(status)) return 2;
        if (SlotStatus.BOOKING_REQUESTED.equals(status)) return 1;
        return 0;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
