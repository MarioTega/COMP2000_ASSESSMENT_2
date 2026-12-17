package com.example.myapplication.ui;

import android.os.Bundle;

import com.example.myapplication.R;

public class BookingsActivity extends BaseEmployeeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        checkAuth(() -> {
            setContentView(R.layout.activity_bookings);
            setupEmployeeScreen("Your Bookings", R.id.menuYourBookings);
        });

        // Empty state is shown by default (activity_bookings.xml).
        // Once bookings exist, hide R.id.emptyState and list them instead.
    }
}
