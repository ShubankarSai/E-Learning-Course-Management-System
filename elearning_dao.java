// UserDAO.java
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    
    public User authenticate(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND is_active = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        }
        return null;
    }
    
    public boolean createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password, email, full_name, user_type) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getFullName());
            stmt.setString(5, user.getUserType());
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<User> getAllUsersByType(String userType) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_type = ? AND is_active = TRUE";
        List<User> users = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userType);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        }
        return users;
    }
    
    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE users SET email = ?, full_name = ?, is_active = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getEmail());
            stmt.setString(2, user.getFullName());
            stmt.setBoolean(3, user.isActive());
            stmt.setInt(4, user.getUserId());
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteUser(int userId) throws SQLException {
        String sql = "UPDATE users SET is_active = FALSE WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setEmail(rs.getString("email"));
        user.setFullName(rs.getString("full_name"));
        user.setUserType(rs.getString("user_type"));
        user.setActive(rs.getBoolean("is_active"));
        return user;
    }
}

// CourseDAO.java
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {
    
    public boolean createCourse(Course course) throws SQLException {
        String sql = "INSERT INTO courses (course_name, course_code, description, instructor_id, category, duration_hours) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, course.getCourseName());
            stmt.setString(2, course.getCourseCode());
            stmt.setString(3, course.getDescription());
            stmt.setInt(4, course.getInstructorId());
            stmt.setString(5, course.getCategory());
            stmt.setInt(6, course.getDurationHours());
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<Course> getAllCourses() throws SQLException {
        String sql = "SELECT * FROM courses WHERE is_active = TRUE";
        List<Course> courses = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                courses.add(extractCourseFromResultSet(rs));
            }
        }
        return courses;
    }
    
    public List<Course> getCoursesByInstructor(int instructorId) throws SQLException {
        String sql = "SELECT * FROM courses WHERE instructor_id = ? AND is_active = TRUE";
        List<Course> courses = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, instructorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                courses.add(extractCourseFromResultSet(rs));
            }
        }
        return courses;
    }
    
    public Course getCourseById(int courseId) throws SQLException {
        String sql = "SELECT * FROM courses WHERE course_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return extractCourseFromResultSet(rs);
            }
        }
        return null;
    }
    
    public boolean updateCourse(Course course) throws SQLException {
        String sql = "UPDATE courses SET course_name = ?, description = ?, category = ?, duration_hours = ? WHERE course_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, course.getCourseName());
            stmt.setString(2, course.getDescription());
            stmt.setString(3, course.getCategory());
            stmt.setInt(4, course.getDurationHours());
            stmt.setInt(5, course.getCourseId());
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteCourse(int courseId) throws SQLException {
        String sql = "UPDATE courses SET is_active = FALSE WHERE course_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    private Course extractCourseFromResultSet(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setCourseId(rs.getInt("course_id"));
        course.setCourseName(rs.getString("course_name"));
        course.setCourseCode(rs.getString("course_code"));
        course.setDescription(rs.getString("description"));
        course.setInstructorId(rs.getInt("instructor_id"));
        course.setCategory(rs.getString("category"));
        course.setDurationHours(rs.getInt("duration_hours"));
        course.setActive(rs.getBoolean("is_active"));
        return course;
    }
}

// EnrollmentDAO.java
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {
    
    public boolean enrollStudent(int studentId, int courseId) throws SQLException {
        String sql = "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, courseId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<Course> getEnrolledCourses(int studentId) throws SQLException {
        String sql = "SELECT c.* FROM courses c JOIN enrollments e ON c.course_id = e.course_id WHERE e.student_id = ? AND e.status = 'active'";
        List<Course> courses = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Course course = new Course();
                course.setCourseId(rs.getInt("course_id"));
                course.setCourseName(rs.getString("course_name"));
                course.setCourseCode(rs.getString("course_code"));
                course.setDescription(rs.getString("description"));
                course.setCategory(rs.getString("category"));
                courses.add(course);
            }
        }
        return courses;
    }
    
    public double getProgressPercentage(int studentId, int courseId) throws SQLException {
        String sql = "SELECT completion_percentage FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, courseId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("completion_percentage");
            }
        }
        return 0.0;
    }
    
    public boolean updateProgress(int enrollmentId, double percentage) throws SQLException {
        String sql = "UPDATE enrollments SET completion_percentage = ? WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, percentage);
            stmt.setInt(2, enrollmentId);
            return stmt.executeUpdate() > 0;
        }
    }
}

// CourseMaterialDAO.java
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseMaterialDAO {
    
    public boolean addMaterial(CourseMaterial material) throws SQLException {
        String sql = "INSERT INTO course_materials (course_id, material_title, material_type, file_path, file_url, order_sequence) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, material.getCourseId());
            stmt.setString(2, material.getMaterialTitle());
            stmt.setString(3, material.getMaterialType());
            stmt.setString(4, material.getFilePath());
            stmt.setString(5, material.getFileUrl());
            stmt.setInt(6, material.getOrderSequence());
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<CourseMaterial> getMaterialsByCourse(int courseId) throws SQLException {
        String sql = "SELECT * FROM course_materials WHERE course_id = ? ORDER BY order_sequence";
        List<CourseMaterial> materials = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                CourseMaterial material = new CourseMaterial();
                material.setMaterialId(rs.getInt("material_id"));
                material.setCourseId(rs.getInt("course_id"));
                material.setMaterialTitle(rs.getString("material_title"));
                material.setMaterialType(rs.getString("material_type"));
                material.setFilePath(rs.getString("file_path"));
                material.setFileUrl(rs.getString("file_url"));
                material.setOrderSequence(rs.getInt("order_sequence"));
                materials.add(material);
            }
        }
        return materials;
    }
    
    public boolean deleteMaterial(int materialId) throws SQLException {
        String sql = "DELETE FROM course_materials WHERE material_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, materialId);
            return stmt.executeUpdate() > 0;
        }
    }
}