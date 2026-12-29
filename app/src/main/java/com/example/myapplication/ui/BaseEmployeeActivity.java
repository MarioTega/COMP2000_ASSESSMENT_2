package com.example.myapplication.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.SystemBarStyle;
import androidx.annotation.ColorRes;
import androidx.annotation.IdRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.myapplication.R;
import com.example.myapplication.data.auth.AuthTokenManager;
import com.example.myapplication.data.entity.AuthSession;
import com.example.myapplication.data.entity.SlotStatus;
import com.example.myapplication.data.repositories.AuthSessionRepo;

/**
 * Shared behaviour for every authenticated screen (both Employee and Manager roles):
 * session validation, role-aware sidebar derived from the Employee menu layout,
 * loading/empty-state helpers, system-bar insets, and booking card builders.
 */
public abstract class BaseEmployeeActivity extends AppCompatActivity {

    protected DrawerLayout drawerLayout;
    protected AuthSession currentSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
    }

    protected boolean isManager() {
        return currentSession != null && currentSession.isManager();
    }

    /**
     * Checks if the current user session is valid off the UI thread.
     * Stores {@link #currentSession} before invoking {@code onAuthenticated}.
     */
    protected void checkAuth(Runnable onAuthenticated) {
        AuthSessionRepo repo = new AuthSessionRepo(this);
        repo.getCurrentSession(session -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (AuthTokenManager.validateSession(session)) {
                currentSession = session;
                onAuthenticated.run();
            } else {
                redirectToLogin();
            }
        });
    }

    protected void signOut() {
        AuthSessionRepo repo = new AuthSessionRepo(this);
        if (currentSession != null && currentSession.getId() != null) {
            repo.deleteSessionById(currentSession.getId(), ignored -> {
                if (!isFinishing() && !isDestroyed()) {
                    redirectToLogin();
                }
            });
        } else {
            redirectToLogin();
        }
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Call right after setContentView().
     *
     * @param title             text shown in the top bar
     * @param currentMenuItemId sidebar item to highlight (e.g. R.id.menuHistory)
     */
    protected void setupEmployeeScreen(String title, @IdRes int currentMenuItemId) {
        drawerLayout = findViewById(R.id.drawerLayout);
        View sidebar = findViewById(R.id.sidebar);
        View topBar = findViewById(R.id.topBar);

        ((TextView) findViewById(R.id.screenTitle)).setText(title);

        final int topBarBasePaddingTop = topBar.getPaddingTop();
        View mainView = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(
                mainView, (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());

                    v.setPadding(
                            systemBars.left,
                            0,
                            systemBars.right,
                            systemBars.bottom
                    );

                    topBar.setPadding(
                            topBar.getPaddingLeft(),
                            topBarBasePaddingTop + systemBars.top,
                            topBar.getPaddingRight(),
                            topBar.getPaddingBottom()
                    );

                    return insets;
                });
        ViewCompat.requestApplyInsets(mainView);

        final int sidebarBasePaddingTop = sidebar.getPaddingTop();
        final int sidebarBasePaddingBottom = sidebar.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(sidebar, (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());

            v.setPadding(
                    v.getPaddingLeft(),
                    sidebarBasePaddingTop + systemBars.top,
                    v.getPaddingRight(),
                    sidebarBasePaddingBottom + systemBars.bottom
            );

            return insets;
        });
        ViewCompat.requestApplyInsets(sidebar);

        findViewById(R.id.menuButton).setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START));

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                            drawerLayout.closeDrawer(GravityCompat.START);
                        } else {
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                });

        setupSidebar(currentMenuItemId);
    }

    // ------------------------------------------------------------------
    // Loading & empty-state helpers
    // ------------------------------------------------------------------

    protected void showLoading() {
        View loading = findViewById(R.id.loadingIndicator);
        View scroll = findViewById(R.id.listScroll);
        View empty = findViewById(R.id.emptyState);
        if (loading != null) loading.setVisibility(View.VISIBLE);
        if (scroll != null) scroll.setVisibility(View.GONE);
        if (empty != null) empty.setVisibility(View.GONE);
    }

    protected void showListState(boolean isEmpty, String emptyTitle, String emptyHint) {
        View loading = findViewById(R.id.loadingIndicator);
        View scroll = findViewById(R.id.listScroll);
        View empty = findViewById(R.id.emptyState);

        if (loading != null) loading.setVisibility(View.GONE);
        if (isEmpty) {
            if (scroll != null) scroll.setVisibility(View.GONE);
            if (empty != null) {
                TextView titleView = findViewById(R.id.emptyText);
                TextView hintView = findViewById(R.id.emptyHint);
                if (titleView != null && emptyTitle != null) titleView.setText(emptyTitle);
                if (hintView != null && emptyHint != null) hintView.setText(emptyHint);
                empty.setVisibility(View.VISIBLE);
            }
        } else {
            if (empty != null) empty.setVisibility(View.GONE);
            if (scroll != null) scroll.setVisibility(View.VISIBLE);
        }
    }

    // ------------------------------------------------------------------
    // Sidebar navigation (derived from Employee layout for Manager)
    // ------------------------------------------------------------------

    private void setupSidebar(@IdRes int currentId) {
        TextView roleLabel = findViewById(R.id.sidebarRoleLabel);
        TextView userLabel = findViewById(R.id.sidebarUserLabel);

        if (roleLabel != null) {
            roleLabel.setText(isManager() ? "MANAGER" : "EMPLOYEE");
        }
        if (userLabel != null && currentSession != null) {
            String display = currentSession.getUsername() != null
                    ? currentSession.getUsername()
                    : "User";
            userLabel.setText(display);
        }

        TextView bookingsItem = findViewById(R.id.menuYourBookings);
        TextView makeBookingItem = findViewById(R.id.menuMakeBooking);
        TextView bookingReqItem = findViewById(R.id.menuBookingRequests);
        TextView cancelReqItem = findViewById(R.id.menuCancellationRequests);
        TextView historyItem = findViewById(R.id.menuHistory);

        if (isManager()) {
            bookingsItem.setText("Your Bookings");
            makeBookingItem.setText("All Rooms & Slots");
            bookingReqItem.setText("Booking Requests");
            cancelReqItem.setText("Cancellation Requests");
            historyItem.setText("Full History");
        } else {
            bookingsItem.setText("Your Bookings");
            makeBookingItem.setText("Make Booking");
            bookingReqItem.setText("Your Booking Requests");
            cancelReqItem.setText("Your Cancellation Requests");
            historyItem.setText("Your History");
        }

        link(R.id.menuYourBookings, BookingsActivity.class, currentId);
        link(R.id.menuMakeBooking, MakeBookingActivity.class, currentId);
        link(R.id.menuBookingRequests, BookingRequestsActivity.class, currentId);
        link(R.id.menuCancellationRequests, CancellationRequestsActivity.class, currentId);
        link(R.id.menuHistory, HistoryActivity.class, currentId);

        View signOutBtn = findViewById(R.id.menuSignOut);
        if (signOutBtn != null) {
            signOutBtn.setOnClickListener(v -> {
                drawerLayout.closeDrawer(GravityCompat.START);
                DialogHelper.showConfirm(this, "Sign out of your account?", this::signOut);
            });
        }
    }

    private void link(@IdRes int viewId, Class<?> target, @IdRes int currentId) {
        TextView item = findViewById(viewId);

        if (viewId == currentId) {
            item.setBackgroundResource(R.drawable.bg_nav_selected);
            item.setTypeface(item.getTypeface(), Typeface.BOLD);
            item.setOnClickListener(v ->
                    drawerLayout.closeDrawer(GravityCompat.START));
        } else {
            item.setOnClickListener(v -> navigateTo(target));
        }
    }

    private void navigateTo(Class<?> target) {
        drawerLayout.closeDrawer(GravityCompat.START);
        Intent intent = new Intent(this, target);

        if (target == BookingsActivity.class) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        } else {
            startActivity(intent);
            if (!(this instanceof BookingsActivity)) {
                finish();
            }
        }
    }

    // ------------------------------------------------------------------
    // Booking card helpers (item_booking.xml)
    // ------------------------------------------------------------------

    protected View addBookingCard(ViewGroup container, String roomName, int capacity) {
        return addBookingCard(container, roomName, capacity, null);
    }

    protected View addBookingCard(ViewGroup container, String roomName, int capacity, String roomType) {
        View card = getLayoutInflater()
                .inflate(R.layout.item_booking, container, false);

        ((TextView) card.findViewById(R.id.roomName)).setText(roomName);
        String capText = capacity + " people capacity";
        if (roomType != null && !roomType.isEmpty()) {
            capText += " \u2022 " + roomType;
        }
        ((TextView) card.findViewById(R.id.roomCapacity)).setText(capText);

        container.addView(card);
        return card;
    }

    /** Soft chip: coloured text on a light tint of the same colour. */
    protected void showStatus(View card, String status, @ColorRes int colorRes) {
        int color = ContextCompat.getColor(this, colorRes);

        TextView badge = card.findViewById(R.id.statusBadge);
        badge.setText(status);
        badge.setTextColor(color);
        badge.setBackgroundTintList(
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 38)));
        badge.setVisibility(View.VISIBLE);
    }

    @ColorRes
    protected int colorForStatus(String status) {
        if (status == null) return R.color.emp_green;
        switch (status) {
            case SlotStatus.AVAILABLE:
            case SlotStatus.BOOKED:
                return R.color.emp_green;
            case SlotStatus.BOOKING_REQUESTED:
            case SlotStatus.CANCELLATION_REQUESTED:
                return R.color.emp_orange;
            case SlotStatus.CANCELLED:
            case SlotStatus.REJECTED:
            case SlotStatus.RESCINDED:
                return R.color.emp_red;
            default:
                return R.color.emp_primary;
        }
    }

    protected void showBookedBy(View card, String label, String username) {
        if (username == null || username.isEmpty()) return;
        TextView view = card.findViewById(R.id.bookedByText);
        view.setText(label + ": " + username);
        view.setVisibility(View.VISIBLE);
    }

    protected void showCancelButton(View card, String label, View.OnClickListener listener) {
        TextView cancel = card.findViewById(R.id.cancelButton);
        cancel.setText(label);
        cancel.setOnClickListener(listener);
        cancel.setVisibility(View.VISIBLE);
    }

    protected void showApproveRejectButtons(
            View card,
            String approveLabel,
            View.OnClickListener onApprove,
            String rejectLabel,
            View.OnClickListener onReject
    ) {
        View row = card.findViewById(R.id.actionRow);
        TextView approve = card.findViewById(R.id.approveButton);
        TextView reject = card.findViewById(R.id.rejectButton);

        row.setVisibility(View.VISIBLE);
        if (onApprove != null) {
            approve.setText(approveLabel);
            approve.setOnClickListener(onApprove);
            approve.setVisibility(View.VISIBLE);
        }
        if (onReject != null) {
            reject.setText(rejectLabel);
            reject.setOnClickListener(onReject);
            reject.setVisibility(View.VISIBLE);
        }
    }

    protected void showDateTime(View card, String date, String time) {
        ((TextView) card.findViewById(R.id.dateText)).setText(date);
        ((TextView) card.findViewById(R.id.timeText)).setText(time);
        card.findViewById(R.id.dateTimeRow).setVisibility(View.VISIBLE);
    }

    protected void showReason(View card, String reason) {
        if (reason == null || reason.trim().isEmpty()) return;
        TextView reasonText = card.findViewById(R.id.reasonText);
        reasonText.setText("Reason: " + reason);
        reasonText.setVisibility(View.VISIBLE);
    }
}
