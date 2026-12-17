
import java.time.LocalDate;
import java.util.Objects;

public class LeaveRequest {
    private final int requestId;
    private final int employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;

    private static int requestCount = 0;

    public LeaveRequest(int requestId, int employeeId) {
        this(requestId, employeeId, LocalDate.now(),
             LocalDate.now().plusDays(1));
    }

    public LeaveRequest(int requestId, int employeeId,
                        LocalDate startDate, LocalDate endDate) {
        if (requestId <= 0 || employeeId <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }
        if (startDate == null || endDate == null ||
            endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Invalid leave dates");
        }

        this.requestId = requestId;
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = "PENDING";
        requestCount++;
    }

    public void approve() {
        if (!status.equals("PENDING")) {
            throw new IllegalStateException("Request is not pending");
        }
        status = "APPROVED";
    }

    public void reject() {
        if (!status.equals("PENDING")) {
            throw new IllegalStateException("Request is not pending");
        }
        status = "REJECTED";
    }

    public String getStatus() {
        return status;
    }

    public static int getRequestCount() {
        return requestCount;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof LeaveRequest)) return false;
        LeaveRequest other = (LeaveRequest) obj;
        return requestId == other.requestId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(requestId);
    }
}
