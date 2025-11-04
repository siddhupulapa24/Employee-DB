import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Employee entity class
class EmployeeDetails {
    private int id;
    private String name;
    private String email;
    private String country;

    public Employee(int id, String name, String email, String country) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.country = country;
    }

    public Employee(String name, String email, String country) {
        this.name = name;
        this.email = email;
        this.country = country;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCountry() { return country; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setCountry(String country) { this.country = country; }

    @Override
    public String toString() {
        return "Employee{id=" + id + ", name='" + name + "', email='" + email + "', country='" + country + "'}";
    }
}

// Main class with DB connection and CRUD operations
public class EmployeeDBApp {

    // Change JDBC URL, USER, PASSWORD as per your DB and credentials

    // For MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/employeeDB";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    // For PostgreSQL, uncomment and comment the above 3 lines:
    // private static final String URL = "jdbc:postgresql://localhost:5432/employeeDB";
    // private static final String USER = "postgres";
    // private static final String PASSWORD = "root";

    // Establish a connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Create employee table if not exists (run once)
    public static void createEmployeeTable() {
        String sql = "CREATE TABLE IF NOT EXISTS employee ("
                + "id INT PRIMARY KEY AUTO_INCREMENT,"  // use SERIAL for PostgreSQL instead of AUTO_INCREMENT
                + "name VARCHAR(100) NOT NULL,"
                + "email VARCHAR(100) NOT NULL UNIQUE,"
                + "country VARCHAR(100) NOT NULL"
                + ")";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Employee table created or already exists.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Insert employee
    public static void insertEmployee(Employee emp) {
        String sql = "INSERT INTO employee (name, email, country) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, emp.getName());
            ps.setString(2, emp.getEmail());
            ps.setString(3, emp.getCountry());
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        emp.setId(generatedKeys.getInt(1));
                    }
                }
            }
            System.out.println("Inserted: " + emp);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Get all employees
    public static List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employee";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Employee emp = new Employee(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("country"));
                employees.add(emp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employees;
    }

    // Update employee
    public static void updateEmployee(Employee emp) {
        String sql = "UPDATE employee SET name=?, email=?, country=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getName());
            ps.setString(2, emp.getEmail());
            ps.setString(3, emp.getCountry());
            ps.setInt(4, emp.getId());
            int rows = ps.executeUpdate();
            System.out.println("Updated employee with ID " + emp.getId() + ": rows affected = " + rows);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Delete employee
    public static void deleteEmployee(int id) {
        String sql = "DELETE FROM employee WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println("Deleted employee with ID " + id + ": rows affected = " + rows);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Main method to test the app
    public static void main(String[] args) {
        createEmployeeTable();

        Employee emp1 = new Employee("Alice Johnson", "alice@example.com", "USA");
        Employee emp2 = new Employee("Bob Smith", "bob@example.com", "UK");

        insertEmployee(emp1);
        insertEmployee(emp2);

        System.out.println("All Employees:");
        getAllEmployees().forEach(System.out::println);

        emp1.setCountry("Canada");
        updateEmployee(emp1);

        System.out.println("After update:");
        getAllEmployees().forEach(System.out::println);

        deleteEmployee(emp2.getId());

        System.out.println("After deletion:");
        getAllEmployees().forEach(System.out::println);
    }
}
