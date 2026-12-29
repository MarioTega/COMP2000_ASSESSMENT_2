package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.myapplication.R;
import com.example.myapplication.data.utils.SlotTimeFormatter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MakeBookingActivity extends BaseEmployeeActivity {

    public static final String EXTRA_DATE_ISO = "extra_date_iso";
    public static final String EXTRA_START_HOUR = "extra_start_hour";

    private static final String PLACEHOLDER = "Select";
    private static final int FIRST_HOUR = 9;
    private static final int LAST_HOUR_EXCLUSIVE = 17;

    private final List<LocalDate> dateValues = new ArrayList<>();
    private final List<Integer> hourValues = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        checkAuth(() -> {
            setContentView(R.layout.activity_make_booking);
            setupEmployeeScreen(
                    isManager() ? "All Rooms & Slots" : "Room Finder",
                    R.id.menuMakeBooking);

            Spinner dateSpinner = findViewById(R.id.dateSpinner);
            Spinner timeSpinner = findViewById(R.id.timeSpinner);

            dateSpinner.setAdapter(createAdapter(buildDateOptions()));
            timeSpinner.setAdapter(createAdapter(buildTimeOptions()));

            findViewById(R.id.checkRoomsButton).setOnClickListener(v -> {
                int datePos = dateSpinner.getSelectedItemPosition();
                int timePos = timeSpinner.getSelectedItemPosition();

                if (datePos == 0 || timePos == 0) {
                    Toast.makeText(this, "Please select a date and a time",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                LocalDate selectedDate = dateValues.get(datePos - 1);
                int selectedHour = hourValues.get(timePos - 1);

                Intent intent = new Intent(this, RoomsFoundActivity.class);
                intent.putExtra(EXTRA_DATE_ISO, selectedDate.toString());
                intent.putExtra(EXTRA_START_HOUR, selectedHour);
                startActivity(intent);
            });
        });
    }

    private ArrayAdapter<String> createAdapter(List<String> options) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, R.layout.item_spinner, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    /** "Select" followed by the next 14 days. */
    private List<String> buildDateOptions() {
        dateValues.clear();
        List<String> labels = new ArrayList<>();
        labels.add(PLACEHOLDER);

        LocalDate today = LocalDate.now();
        for (int i = 0; i < 14; i++) {
            LocalDate date = today.plusDays(i);
            dateValues.add(date);
            labels.add(SlotTimeFormatter.formatDayLabel(date));
        }
        return labels;
    }

    /** "Select" followed by hourly slots from 09:00 to 17:00. */
    private List<String> buildTimeOptions() {
        hourValues.clear();
        List<String> labels = new ArrayList<>();
        labels.add(PLACEHOLDER);

        for (int hour = FIRST_HOUR; hour < LAST_HOUR_EXCLUSIVE; hour++) {
            hourValues.add(hour);
            labels.add(String.format(Locale.getDefault(),
                    "%02d:00 to %02d:00", hour, hour + 1));
        }
        return labels;
    }
}
