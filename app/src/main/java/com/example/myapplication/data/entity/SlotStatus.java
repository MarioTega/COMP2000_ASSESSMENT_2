package com.example.myapplication.data.entity;

/**
 * Valid lifecycle states for a {@link MeetingSlots} record.
 *
 * Employee flow:
 *   (none) -> BOOKING_REQUESTED -> BOOKED -> CANCELLATION_REQUESTED -> CANCELLED
 *                              \-> RESCINDED (by employee)
 *                              \-> REJECTED  (by manager)
 *                                         \-> BOOKED (cancellation rejected or withdrawn)
 *
 * Manager flow:
 *   (none) -> BOOKED -> CANCELLED (direct, no request step)
 */
public final class SlotStatus {
    public static final String AVAILABLE = "available";
    public static final String BOOKING_REQUESTED = "pending";
    public static final String BOOKED = "booked";
    public static final String CANCELLATION_REQUESTED = "cancellation_pending";
    public static final String CANCELLED = "cancelled";
    public static final String REJECTED = "rejected";
    public static final String RESCINDED = "rescinded";

    private SlotStatus() {}

    public static boolean isConfirmedBooking(String status) {
        return BOOKED.equals(status) || CANCELLATION_REQUESTED.equals(status);
    }

    public static boolean blocksAvailability(String status) {
        return BOOKED.equals(status)
                || BOOKING_REQUESTED.equals(status)
                || CANCELLATION_REQUESTED.equals(status);
    }

    public static String displayLabel(String status) {
        if (status == null) return "available";
        switch (status) {
            case BOOKING_REQUESTED:
                return "pending";
            case BOOKED:
                return "booked";
            case CANCELLATION_REQUESTED:
                return "cancel requested";
            case CANCELLED:
                return "cancelled";
            case REJECTED:
                return "rejected";
            case RESCINDED:
                return "rescinded";
            default:
                return status;
        }
    }
}
