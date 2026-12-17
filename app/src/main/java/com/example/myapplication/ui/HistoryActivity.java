package com.example.myapplication.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import com.example.myapplication.R;

public class HistoryActivity extends BaseEmployeeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        checkAuth(() -> {
            setContentView(R.layout.activity_booking_list);
            setupEmployeeScreen("Your History", R.id.menuHistory);

            LinearLayout container = findViewById(R.id.listContainer);

            // Sample data
            View roomX = addBookingCard(container, "Room X", 6);
            showDateTime(roomX, "02-11-26", "10:00 to 11:00");

            View roomY = addBookingCard(container, "Room Y", 12);
            showDateTime(roomY, "03-11-26", "13:00 to 14:00");
        });
    }
}
