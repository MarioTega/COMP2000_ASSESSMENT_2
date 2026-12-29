package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import com.example.myapplication.R;
import com.example.myapplication.data.entity.SlotStatus;
import com.example.myapplication.data.repositories.BookingRepository;
import com.example.myapplication.data.utils.SlotTimeFormatter;

import java.time.LocalDate;
import java.time.ZonedDateTime;

public class RoomsFoundActivity extends BaseEmployeeActivity {

    private BookingRepository bookingRepo;
    private LinearLayout listContainer;
    private ZonedDateTime slotStart;
    private ZonedDateTime slotEnd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bookingRepo = new BookingRepository(this);

        checkAuth(() -> {
            setContentView(R.layout.activity_booking_list);
            setupEmployeeScreen(
                    isManager() ? "All Rooms & Slots" : "Available Rooms",
                    R.id.menuMakeBooking);

            listContainer = findViewById(R.id.listContainer);

            String dateIso = getIntent().getStringExtra(MakeBookingActivity.EXTRA_DATE_ISO);
            int startHour = getIntent().getIntExtra(MakeBookingActivity.EXTRA_START_HOUR, 10);
            LocalDate selectedDate = dateIso != null
                    ? LocalDate.parse(dateIso)
                    : LocalDate.now().plusDays(1);

            slotStart = SlotTimeFormatter.atHour(selectedDate, startHour);
            slotEnd = SlotTimeFormatter.atHour(selectedDate, startHour + 1);

            loadRooms();
        });
    }

    private void loadRooms() {
        showLoading();
        bookingRepo.getRoomsForTimeWindow(currentSession, slotStart, slotEnd, rooms -> {
            if (isFinishing() || isDestroyed()) return;
            listContainer.removeAllViews();

            String dateText = SlotTimeFormatter.formatDate(slotStart);
            String windowText = SlotTimeFormatter.formatWindow(slotStart, slotEnd);

            for (BookingRepository.RoomAvailability item : rooms) {
                View card = addBookingCard(
                        listContainer,
                        item.room.getName(),
                        item.room.getCapacity(),
                        item.room.getType());
                showStatus(card, SlotStatus.displayLabel(item.status), colorForStatus(item.status));
                showDateTime(card, dateText, windowText);

                if (SlotStatus.AVAILABLE.equals(item.status)) {
                    card.setOnClickListener(v -> confirmBook(item));
                } else if (isManager()) {
                    String whoLabel = SlotStatus.BOOKING_REQUESTED.equals(item.status)
                            ? "Requested by"
                            : "Booked by";
                    showBookedBy(card, whoLabel, item.bookedByName);

                    if (SlotStatus.isConfirmedBooking(item.status) && item.activeSlotId != null) {
                        showCancelButton(card, "Cancel", v ->
                                DialogHelper.showReasonConfirm(
                                        this,
                                        "Cancel booking for " + item.room.getName() + "?",
                                        "Reason for cancelling (optional)",
                                        reason -> bookingRepo.cancelBookingDirectly(
                                                currentSession, item.activeSlotId, reason, result -> {
                                                    if (isFinishing() || isDestroyed()) return;
                                                    DialogHelper.showMessage(
                                                            this, result.message, result.success, this::loadRooms);
                                                })));
                    }
                }
            }

            showListState(
                    rooms.isEmpty(),
                    "No available rooms for this slot",
                    "Go back and choose another date or time");
        });
    }

    private void confirmBook(BookingRepository.RoomAvailability item) {
        String prompt = isManager()
                ? "Book " + item.room.getName() + " directly for "
                        + SlotTimeFormatter.formatDate(slotStart) + " "
                        + SlotTimeFormatter.formatWindow(slotStart, slotEnd) + "?"
                : "Submit a booking request for " + item.room.getName() + "?";

        DialogHelper.showConfirm(this, prompt, () ->
                bookingRepo.submitBookingOrRequest(
                        currentSession,
                        item.room.getId(),
                        slotStart,
                        slotEnd,
                        result -> {
                            if (isFinishing() || isDestroyed()) return;
                            Runnable after = result.success
                                    ? (isManager() ? this::goHome : this::goToRequests)
                                    : null;
                            DialogHelper.showMessage(this, result.message, result.success, after);
                        }));
    }

    private void goHome() {
        Intent intent = new Intent(this, BookingsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void goToRequests() {
        Intent intent = new Intent(this, BookingRequestsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}
