// DatabaseConnection.java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/elearning_db";
    private static final String USER = "root";
    private static final String PASSWORD = "your_password";
    
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found", e);
        }
    }
}

// User.java
public class User {
    private int userId;
    private String username;
    private String password;
    private String email;
    private String fullName;
    private String userType;
    private boolean isActive;
    
    // Constructors
    public User() {}
    
    public User(String username, String password, String email, String fullName, String userType) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.fullName = fullName;
        this.userType = userType;
        this.isActive = true;
    }
    
    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}

// Course.java
public class Course {
    private int courseId;
    private String courseName;
    private String courseCode;
    private String description;
    private int instructorId;
    private String category;
    private int durationHours;
    private boolean isActive;
    
    // Constructors
    public Course() {}
    
    public Course(String courseName, String courseCode, String description, 
                  int instructorId, String category, int durationHours) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.description = description;
        this.instructorId = instructorId;
        this.category = category;
        this.durationHours = durationHours;
        this.isActive = true;
    }
    
    // Getters and Setters
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public int getInstructorId() { return instructorId; }
    public void setInstructorId(int instructorId) { this.instructorId = instructorId; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public int getDurationHours() { return durationHours; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}

// CourseMaterial.java
public class CourseMaterial {
    private int materialId;
    private int courseId;
    private String materialTitle;
    private String materialType;
    private String filePath;
    private String fileUrl;
    private int orderSequence;
    
    // Constructors
    public CourseMaterial() {}
    
    public CourseMaterial(int courseId, String materialTitle, String materialType, 
                          String filePath, String fileUrl, int orderSequence) {
        this.courseId = courseId;
        this.materialTitle = materialTitle;
        this.materialType = materialType;
        this.filePath = filePath;
        this.fileUrl = fileUrl;
        this.orderSequence = orderSequence;
    }
    
    // Getters and Setters
    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }
    
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    
    public String getMaterialTitle() { return materialTitle; }
    public void setMaterialTitle(String materialTitle) { this.materialTitle = materialTitle; }
    
    public String getMaterialType() { return materialType; }
    public void setMaterialType(String materialType) { this.materialType = materialType; }
    
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    
    public int getOrderSequence() { return orderSequence; }
    public void setOrderSequence(int orderSequence) { this.orderSequence = orderSequence; }
}

// Enrollment.java
public class Enrollment {
    private int enrollmentId;
    private int studentId;
    private int courseId;
    private String status;
    private double completionPercentage;
    
    // Constructors
    public Enrollment() {}
    
    public Enrollment(int studentId, int courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.status = "active";
        this.completionPercentage = 0.0;
    }
    
    // Getters and Setters
    public int getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }
    
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public double getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(double completionPercentage) { 
        this.completionPercentage = completionPercentage; 
    }
}