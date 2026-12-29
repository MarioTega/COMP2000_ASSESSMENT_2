package com.example.myapplication.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import com.example.myapplication.R;
import com.example.myapplication.data.entity.BookingSlotDetail;
import com.example.myapplication.data.entity.SlotStatus;
import com.example.myapplication.data.repositories.BookingRepository;
import com.example.myapplication.data.utils.SlotTimeFormatter;

public class CancellationRequestsActivity extends BaseEmployeeActivity {

    private BookingRepository bookingRepo;
    private LinearLayout listContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bookingRepo = new BookingRepository(this);

        checkAuth(() -> {
            setContentView(R.layout.activity_booking_list);
            setupEmployeeScreen(
                    isManager() ? "Cancellation Requests" : "Your Cancellation Requests",
                    R.id.menuCancellationRequests);

            listContainer = findViewById(R.id.listContainer);
            loadRequests();
        });
    }

    private void loadRequests() {
        showLoading();
        bookingRepo.getCancellationRequests(currentSession, items -> {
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
                    showBookedBy(card, "Booked by", item.booked_by_name);
                    if (SlotStatus.CANCELLATION_REQUESTED.equals(item.status)) {
                        showApproveRejectButtons(
                                card,
                                "Approve",
                                v -> DialogHelper.showConfirm(
                                        this,
                                        "Approve cancellation for " + item.room_name + "?",
                                        () -> bookingRepo.approveCancellationRequest(
                                                currentSession, item.id, result -> {
                                                    if (isFinishing() || isDestroyed()) return;
                                                    DialogHelper.showMessage(
                                                            this, result.message, result.success, this::loadRequests);
                                                })),
                                "Decline",
                                v -> DialogHelper.showConfirm(
                                        this,
                                        "Decline cancellation and keep this booking?",
                                        () -> bookingRepo.rejectCancellationRequest(
                                                currentSession, item.id, result -> {
                                                    if (isFinishing() || isDestroyed()) return;
                                                    DialogHelper.showMessage(
                                                            this, result.message, result.success, this::loadRequests);
                                                })));
                    }
                } else if (SlotStatus.CANCELLATION_REQUESTED.equals(item.status)) {
                    showCancelButton(card, "Withdraw", v ->
                            DialogHelper.showConfirm(
                                    this,
                                    "Withdraw cancellation request and keep this booking?",
                                    () -> bookingRepo.withdrawCancellationRequest(
                                            currentSession, item.id, result -> {
                                                if (isFinishing() || isDestroyed()) return;
                                                DialogHelper.showMessage(
                                                        this, result.message, result.success, this::loadRequests);
                                            })));
                }
            }

            showListState(
                    items.isEmpty(),
                    "No cancellation requests",
                    isManager()
                            ? "Employee cancellation requests will appear here for review"
                            : "Cancellation requests you submit will appear here");
        });
    }
}
