package com.example.myapplication.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import com.example.myapplication.R;
import com.example.myapplication.data.entity.BookingSlotDetail;
import com.example.myapplication.data.entity.SlotStatus;
import com.example.myapplication.data.repositories.BookingRepository;
import com.example.myapplication.data.utils.SlotTimeFormatter;

public class BookingRequestsActivity extends BaseEmployeeActivity {

    private BookingRepository bookingRepo;
    private LinearLayout listContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bookingRepo = new BookingRepository(this);

        checkAuth(() -> {
            setContentView(R.layout.activity_booking_list);
            setupEmployeeScreen(
                    isManager() ? "Booking Requests" : "Your Booking Requests",
                    R.id.menuBookingRequests);

            listContainer = findViewById(R.id.listContainer);
            loadRequests();
        });
    }

    private void loadRequests() {
        showLoading();
        bookingRepo.getBookingRequests(currentSession, items -> {
            if (isFinishing() || isDestroyed()) return;
            listContainer.removeAllViews();

            for (BookingSlotDetail item : items) {
                View card = addBookingCard(
                        listContainer, item.room_name, item.room_capacity, item.room_type);
                String badgeText = (!isManager() && SlotStatus.BOOKED.equals(item.status))
                        ? "approved"
                        : SlotStatus.displayLabel(item.status);
                showStatus(card, badgeText, colorForStatus(item.status));
                showDateTime(card,
                        SlotTimeFormatter.formatDate(item.meeting_start),
                        SlotTimeFormatter.formatWindow(item.meeting_start, item.meeting_end));
                showReason(card, item.reason);

                if (isManager()) {
                    showBookedBy(card, "Requested by", item.booked_by_name);
                    if (SlotStatus.BOOKING_REQUESTED.equals(item.status)) {
                        showApproveRejectButtons(
                                card,
                                "Approve",
                                v -> DialogHelper.showConfirm(
                                        this,
                                        "Approve booking request from " + item.booked_by_name + " for "
                                                + item.room_name + "?",
                                        () -> bookingRepo.approveBookingRequest(
                                                currentSession, item.id, result -> {
                                                    if (isFinishing() || isDestroyed()) return;
                                                    DialogHelper.showMessage(
                                                            this, result.message, result.success, this::loadRequests);
                                                })),
                                "Reject",
                                v -> DialogHelper.showReasonConfirm(
                                        this,
                                        "Reject booking request from " + item.booked_by_name + "?",
                                        "Reason for rejection (optional)",
                                        reason -> bookingRepo.rejectBookingRequest(
                                                currentSession, item.id, reason, result -> {
                                                    if (isFinishing() || isDestroyed()) return;
                                                    DialogHelper.showMessage(
                                                            this, result.message, result.success, this::loadRequests);
                                                })));
                    }
                } else if (SlotStatus.BOOKING_REQUESTED.equals(item.status)) {
                    showCancelButton(card, "Rescind", v ->
                            DialogHelper.showConfirm(
                                    this,
                                    "Rescind your pending request for " + item.room_name + "?",
                                    () -> bookingRepo.rescindBookingRequest(
                                            currentSession, item.id, result -> {
                                                if (isFinishing() || isDestroyed()) return;
                                                DialogHelper.showMessage(
                                                        this, result.message, result.success, this::loadRequests);
                                            })));
                }
            }

            showListState(
                    items.isEmpty(),
                    "No booking requests",
                    isManager()
                            ? "Employee booking requests will appear here for review"
                            : "Requests you submit from Make Booking will appear here");
        });
    }
}
