package com.example.myapplication.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.ZonedDateTime;

@Entity(
        tableName = "meeting_slots",
        foreignKeys = @ForeignKey(
                entity = Rooms.class,
                parentColumns = "id",
                childColumns = "room_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index(value = {"id"}, unique = true),
                @Index(value = {"room_id"}),
                @Index(value = {"booked_by"}),
                @Index(value = {"status"})
        }
)
public class MeetingSlots {
    @PrimaryKey(autoGenerate = true)
    private Long id;

    @ColumnInfo(name = "meeting_start")
    private ZonedDateTime meeting_start;

    @ColumnInfo(name = "meeting_end")
    private ZonedDateTime meeting_end;

    @ColumnInfo(name = "room_id")
    private Long room_id;

    /** Matches API User._id (e.g. "6b21c92aaf2167fb99c151fa"). */
    @ColumnInfo(name = "booked_by")
    private String booked_by;

    /** Snapshot of the booker's username for display in Manager views and history. */
    @ColumnInfo(name = "booked_by_name")
    private String booked_by_name;

    /** One of {@link SlotStatus}. */
    @ColumnInfo(name = "status")
    private String status;

    @ColumnInfo(name = "reason")
    private String reason;

    @ColumnInfo(name = "updated_at")
    private ZonedDateTime updated_at;

    @ColumnInfo(name = "locked_by")
    private Long sessionId;

    @ColumnInfo(name = "locked_expiry")
    private ZonedDateTime locked_expiry;

    public MeetingSlots() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ZonedDateTime getMeeting_start() { return meeting_start; }
    public void setMeeting_start(ZonedDateTime meeting_start) { this.meeting_start = meeting_start; }

    public ZonedDateTime getMeeting_end() { return meeting_end; }
    public void setMeeting_end(ZonedDateTime meeting_end) { this.meeting_end = meeting_end; }

    public Long getRoom_id() { return room_id; }
    public void setRoom_id(Long room_id) { this.room_id = room_id; }

    public String getBooked_by() { return booked_by; }
    public void setBooked_by(String booked_by) { this.booked_by = booked_by; }

    public String getBooked_by_name() { return booked_by_name; }
    public void setBooked_by_name(String booked_by_name) { this.booked_by_name = booked_by_name; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public ZonedDateTime getUpdated_at() { return updated_at; }
    public void setUpdated_at(ZonedDateTime updated_at) { this.updated_at = updated_at; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public ZonedDateTime getLocked_expiry() { return locked_expiry; }
    public void setLocked_expiry(ZonedDateTime locked_expiry) { this.locked_expiry = locked_expiry; }
}
