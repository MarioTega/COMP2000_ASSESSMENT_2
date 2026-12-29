package com.example.myapplication.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import com.example.myapplication.R;
import com.example.myapplication.data.entity.BookingSlotDetail;
import com.example.myapplication.data.entity.SlotStatus;
import com.example.myapplication.data.repositories.BookingRepository;
import com.example.myapplication.data.utils.SlotTimeFormatter;

public class HistoryActivity extends BaseEmployeeActivity {

    private BookingRepository bookingRepo;
    private LinearLayout listContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bookingRepo = new BookingRepository(this);

        checkAuth(() -> {
            setContentView(R.layout.activity_booking_list);
            setupEmployeeScreen(
                    isManager() ? "Full History" : "Your History",
                    R.id.menuHistory);

            listContainer = findViewById(R.id.listContainer);
            loadHistory();
        });
    }

    private void loadHistory() {
        showLoading();
        bookingRepo.getHistory(currentSession, items -> {
            if (isFinishing() || isDestroyed()) return;
            listContainer.removeAllViews();

            for (BookingSlotDetail item : items) {
                View card = addBookingCard(
                        listContainer, item.room_name, item.room_capacity, item.room_type);
                String label = SlotStatus.BOOKED.equals(item.status)
                        ? "completed"
                        : SlotStatus.displayLabel(item.status);
                showStatus(card, label, colorForStatus(item.status));
                showDateTime(card,
                        SlotTimeFormatter.formatDate(item.meeting_start),
                        SlotTimeFormatter.formatWindow(item.meeting_start, item.meeting_end));
                if (isManager()) {
                    showBookedBy(card, "Booked by", item.booked_by_name);
                }
                showReason(card, item.reason);
            }

            showListState(
                    items.isEmpty(),
                    "No booking history yet",
                    isManager()
                            ? "Completed, cancelled, and rejected bookings across all users will appear here"
                            : "Your past bookings and closed requests will appear here");
        });
    }
}
