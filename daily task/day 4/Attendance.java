
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class Attendance {
    private final int attendanceId;
    private final int employeeId;
    private LocalDate date;
    private LocalTime checkIn;
    private LocalTime checkOut;

    private static int attendanceCount = 0;

    public Attendance(int attendanceId, int employeeId) {
        this(attendanceId, employeeId, LocalDate.now());
    }

    public Attendance(int attendanceId, int employeeId, LocalDate date) {
        if (attendanceId <= 0 || employeeId <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.date = Objects.requireNonNull(date);
        attendanceCount++;
    }

    public void checkIn(LocalTime time) {
        if (checkIn != null) {
            throw new IllegalStateException("Already checked in");
        }
        checkIn = Objects.requireNonNull(time);
    }

    public void checkOut(LocalTime time) {
        if (checkIn == null) {
            throw new IllegalStateException("Check-in required first");
        }
        if (time == null || !time.isAfter(checkIn)) {
            throw new IllegalArgumentException("Invalid check-out time");
        }
        checkOut = time;
    }

    public static int getAttendanceCount() {
        return attendanceCount;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Attendance)) return false;
        Attendance other = (Attendance) obj;
        return attendanceId == other.attendanceId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(attendanceId);
    }
}
