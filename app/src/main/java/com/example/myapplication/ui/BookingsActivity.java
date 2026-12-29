package com.example.myapplication.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import com.example.myapplication.R;
import com.example.myapplication.data.entity.BookingSlotDetail;
import com.example.myapplication.data.entity.SlotStatus;
import com.example.myapplication.data.repositories.BookingRepository;
import com.example.myapplication.data.utils.SlotTimeFormatter;

public class BookingsActivity extends BaseEmployeeActivity {

    private BookingRepository bookingRepo;
    private LinearLayout listContainer;
    private boolean initialized;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bookingRepo = new BookingRepository(this);

        checkAuth(() -> {
            setContentView(R.layout.activity_bookings);
            setupEmployeeScreen("Your Bookings", R.id.menuYourBookings);
            listContainer = findViewById(R.id.listContainer);
            initialized = true;
            loadBookings();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (initialized && currentSession != null) {
            loadBookings();
        }
    }

    private void loadBookings() {
        showLoading();
        bookingRepo.getCurrentBookings(currentSession, items -> {
            if (isFinishing() || isDestroyed()) return;
            listContainer.removeAllViews();

            for (BookingSlotDetail item : items) {
                View card = addBookingCard(
                        listContainer, item.room_name, item.room_capacity, item.room_type);
                showStatus(card, SlotStatus.displayLabel(item.status), colorForStatus(item.status));
                showDateTime(card,
                        SlotTimeFormatter.formatDate(item.meeting_start),
                        SlotTimeFormatter.formatWindow(item.meeting_start, item.meeting_end));
                showReason(card, item.reason);

                if (isManager()) {
                    showCancelButton(card, "Cancel", v ->
                            DialogHelper.showReasonConfirm(
                                    this,
                                    "Cancel your booking for " + item.room_name + "?",
                                    "Reason for cancelling (optional)",
                                    reason -> bookingRepo.cancelBookingDirectly(
                                            currentSession, item.id, reason, result -> {
                                                if (isFinishing() || isDestroyed()) return;
                                                DialogHelper.showMessage(
                                                        this, result.message, result.success, this::loadBookings);
                                            })));
                } else if (SlotStatus.BOOKED.equals(item.status)) {
                    showCancelButton(card, "Request Cancel", v ->
                            DialogHelper.showReasonConfirm(
                                    this,
                                    "Request cancellation for " + item.room_name + "?",
                                    "Reason for cancellation",
                                    reason -> bookingRepo.requestCancellation(
                                            currentSession, item.id, reason, result -> {
                                                if (isFinishing() || isDestroyed()) return;
                                                DialogHelper.showMessage(
                                                        this, result.message, result.success, this::loadBookings);
                                            })));
                } else if (SlotStatus.CANCELLATION_REQUESTED.equals(item.status)) {
                    showCancelButton(card, "Withdraw", v ->
                            DialogHelper.showConfirm(
                                    this,
                                    "Withdraw cancellation request and keep this booking?",
                                    () -> bookingRepo.withdrawCancellationRequest(
                                            currentSession, item.id, result -> {
                                                if (isFinishing() || isDestroyed()) return;
                                                DialogHelper.showMessage(
                                                        this, result.message, result.success, this::loadBookings);
                                            })));
                }
            }

            showListState(
                    items.isEmpty(),
                    "You have no upcoming bookings",
                    isManager()
                            ? "Open All Rooms & Slots from the menu to book directly"
                            : "Open Make Booking from the menu to request a room");
        });
    }
}
