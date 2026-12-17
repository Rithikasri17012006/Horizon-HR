
import java.util.Objects;

public class Employee {
    private final int employeeId;
    private String name;
    private String department;

    private static int employeeCount = 0;

    public Employee(int employeeId, String name) {
        this(employeeId, name, "Unassigned");
    }

    public Employee(int employeeId, String name, String department) {
        if (employeeId <= 0) {
            throw new IllegalArgumentException("Invalid employee ID");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Employee name is required");
        }

        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
        employeeCount++;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department is required");
        }
        this.department = department;
    }

    public static int getEmployeeCount() {
        return employeeCount;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Employee)) return false;
        Employee other = (Employee) obj;
        return employeeId == other.employeeId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(employeeId);
    }
}
