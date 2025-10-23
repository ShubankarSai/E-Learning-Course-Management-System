// LoginServlet.java
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        try {
            User user = userDAO.authenticate(username, password);
            
            if (user != null) {
                HttpSession session = request.getSession();
                session.setAttribute("user", user);
                session.setAttribute("userId", user.getUserId());
                session.setAttribute("userType", user.getUserType());
                
                // Redirect based on user type
                switch (user.getUserType()) {
                    case "admin":
                        response.sendRedirect("admin-dashboard.jsp");
                        break;
                    case "instructor":
                        response.sendRedirect("instructor-dashboard.jsp");
                        break;
                    case "student":
                        response.sendRedirect("student-dashboard.jsp");
                        break;
                }
            } else {
                request.setAttribute("error", "Invalid username or password");
                request.getRequestDispatcher("login.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Database error occurred");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}

// CourseServlet.java
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/course")
public class CourseServlet extends HttpServlet {
    private CourseDAO courseDAO = new CourseDAO();
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        try {
            switch (action) {
                case "list":
                    listCourses(request, response);
                    break;
                case "view":
                    viewCourse(request, response);
                    break;
                case "instructorCourses":
                    listInstructorCourses(request, response);
                    break;
                default:
                    listCourses(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Database error", e);
        }
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        try {
            switch (action) {
                case "create":
                    createCourse(request, response);
                    break;
                case "update":
                    updateCourse(request, response);
                    break;
                case "delete":
                    deleteCourse(request, response);
                    break;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Database error", e);
        }
    }
    
    private void listCourses(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, ServletException, IOException {
        List<Course> courses = courseDAO.getAllCourses();
        request.setAttribute("courses", courses);
        request.getRequestDispatcher("courses.jsp").forward(request, response);
    }
    
    private void viewCourse(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, ServletException, IOException {
        int courseId = Integer.parseInt(request.getParameter("id"));
        Course course = courseDAO.getCourseById(courseId);
        request.setAttribute("course", course);
        request.getRequestDispatcher("course-detail.jsp").forward(request, response);
    }
    
    private void listInstructorCourses(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, ServletException, IOException {
        HttpSession session = request.getSession();
        int instructorId = (int) session.getAttribute("userId");
        List<Course> courses = courseDAO.getCoursesByInstructor(instructorId);
        request.setAttribute("courses", courses);
        request.getRequestDispatcher("instructor-courses.jsp").forward(request, response);
    }
    
    private void createCourse(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, ServletException, IOException {
        HttpSession session = request.getSession();
        int instructorId = (int) session.getAttribute("userId");
        
        Course course = new Course(
            request.getParameter("courseName"),
            request.getParameter("courseCode"),
            request.getParameter("description"),
            instructorId,
            request.getParameter("category"),
            Integer.parseInt(request.getParameter("durationHours"))
        );
        
        boolean success = courseDAO.createCourse(course);
        
        if (success) {
            response.sendRedirect("course?action=instructorCourses");
        } else {
            request.setAttribute("error", "Failed to create course");
            request.getRequestDispatcher("add-course.jsp").forward(request, response);
        }
    }
    
    private void updateCourse(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, IOException {
        Course course = new Course();
        course.setCourseId(Integer.parseInt(request.getParameter("courseId")));
        course.setCourseName(request.getParameter("courseName"));
        course.setDescription(request.getParameter("description"));
        course.setCategory(request.getParameter("category"));
        course.setDurationHours(Integer.parseInt(request.getParameter("durationHours")));
        
        courseDAO.updateCourse(course);
        response.sendRedirect("course?action=view&id=" + course.getCourseId());
    }
    
    private void deleteCourse(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, IOException {
        int courseId = Integer.parseInt(request.getParameter("courseId"));
        courseDAO.deleteCourse(courseId);
        response.sendRedirect("course?action=list");
    }
}

// EnrollmentServlet.java
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/enrollment")
public class EnrollmentServlet extends HttpServlet {
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        int studentId = (int) session.getAttribute("userId");
        
        try {
            if ("enroll".equals(action)) {
                int courseId = Integer.parseInt(request.getParameter("courseId"));
                boolean success = enrollmentDAO.enrollStudent(studentId, courseId);
                
                if (success) {
                    response.sendRedirect("student-dashboard.jsp?message=Enrolled successfully");
                } else {
                    response.sendRedirect("courses.jsp?error=Enrollment failed");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Database error", e);
        }
    }
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        int studentId = (int) session.getAttribute("userId");
        
        try {
            List<Course> enrolledCourses = enrollmentDAO.getEnrolledCourses(studentId);
            request.setAttribute("enrolledCourses", enrolledCourses);
            request.getRequestDispatcher("my-courses.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Database error", e);
        }
    }
}

// MaterialServlet.java
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.annotation.MultipartConfig;
import java.io.IOException;
import java.io.File;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/material")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2,  // 2MB
    maxFileSize = 1024 * 1024 * 10,       // 10MB
    maxRequestSize = 1024 * 1024 * 50     // 50MB
)
public class MaterialServlet extends HttpServlet {
    private CourseMaterialDAO materialDAO = new CourseMaterialDAO();
    private static final String UPLOAD_DIR = "uploads";
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        int courseId = Integer.parseInt(request.getParameter("courseId"));
        
        try {
            List<CourseMaterial> materials = materialDAO.getMaterialsByCourse(courseId);
            request.setAttribute("materials", materials);
            request.getRequestDispatcher("course-materials.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Database error", e);
        }
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        try {
            if ("upload".equals(action)) {
                uploadMaterial(request, response);
            } else if ("delete".equals(action)) {
                deleteMaterial(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Database error", e);
        }
    }
    
    private void uploadMaterial(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException, SQLException {
        
        int courseId = Integer.parseInt(request.getParameter("courseId"));
        String materialTitle = request.getParameter("materialTitle");
        String materialType = request.getParameter("materialType");
        String fileUrl = request.getParameter("fileUrl");
        int orderSequence = Integer.parseInt(request.getParameter("orderSequence"));
        
        String filePath = null;
        
        // Handle file upload if type is not link
        if (!"link".equals(materialType)) {
            Part filePart = request.getPart("file");
            String fileName = getFileName(filePart);
            
            if (fileName != null && !fileName.isEmpty()) {
                String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdir();
                
                filePath = UPLOAD_DIR + File.separator + System.currentTimeMillis() + "_" + fileName;
                filePart.write(uploadPath + File.separator + fileName);
            }
        }
        
        CourseMaterial material = new CourseMaterial(
            courseId, materialTitle, materialType, filePath, fileUrl, orderSequence
        );
        
        boolean success = materialDAO.addMaterial(material);
        
        if (success) {
            response.sendRedirect("material?courseId=" + courseId);
        } else {
            request.setAttribute("error", "Failed to upload material");
            request.getRequestDispatcher("upload-material.jsp").forward(request, response);
        }
    }
    
    private void deleteMaterial(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, IOException {
        int materialId = Integer.parseInt(request.getParameter("materialId"));
        int courseId = Integer.parseInt(request.getParameter("courseId"));
        
        materialDAO.deleteMaterial(materialId);
        response.sendRedirect("material?courseId=" + courseId);
    }
    
    private String getFileName(Part part) {
        String contentDisp = part.getHeader("content-disposition");
        String[] tokens = contentDisp.split(";");
        for (String token : tokens) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf("=") + 2, token.length() - 1);
            }
        }
        return "";
    }
}

// AdminServlet.java
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private CourseDAO courseDAO = new CourseDAO();
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        try {
            switch (action) {
                case "dashboard":
                    loadDashboard(request, response);
                    break;
                case "users":
                    listUsers(request, response);
                    break;
                case "courses":
                    listAllCourses(request, response);
                    break;
                default:
                    loadDashboard(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Database error", e);
        }
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        try {
            switch (action) {
                case "createUser":
                    createUser(request, response);
                    break;
                case "updateUser":
                    updateUser(request, response);
                    break;
                case "deleteUser":
                    deleteUser(request, response);
                    break;
                case "createCourse":
                    createCourseAsAdmin(request, response);
                    break;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Database error", e);
        }
    }
    
    private void loadDashboard(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, ServletException, IOException {
        List<Course> courses = courseDAO.getAllCourses();
        List<User> instructors = userDAO.getAllUsersByType("instructor");
        List<User> students = userDAO.getAllUsersByType("student");
        
        request.setAttribute("totalCourses", courses.size());
        request.setAttribute("totalInstructors", instructors.size());
        request.setAttribute("totalStudents", students.size());
        request.setAttribute("courses", courses);
        
        request.getRequestDispatcher("admin-dashboard.jsp").forward(request, response);
    }
    
    private void listUsers(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, ServletException, IOException {
        String userType = request.getParameter("type");
        List<User> users;
        
        if (userType != null && !userType.isEmpty()) {
            users = userDAO.getAllUsersByType(userType);
        } else {
            users = new java.util.ArrayList<>();
            users.addAll(userDAO.getAllUsersByType("instructor"));
            users.addAll(userDAO.getAllUsersByType("student"));
        }
        
        request.setAttribute("users", users);
        request.getRequestDispatcher("manage-users.jsp").forward(request, response);
    }
    
    private void listAllCourses(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, ServletException, IOException {
        List<Course> courses = courseDAO.getAllCourses();
        request.setAttribute("courses", courses);
        request.getRequestDispatcher("manage-courses.jsp").forward(request, response);
    }
    
    private void createUser(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, IOException {
        User user = new User(
            request.getParameter("username"),
            request.getParameter("password"),
            request.getParameter("email"),
            request.getParameter("fullName"),
            request.getParameter("userType")
        );
        
        boolean success = userDAO.createUser(user);
        
        if (success) {
            response.sendRedirect("admin?action=users&message=User created successfully");
        } else {
            response.sendRedirect("admin?action=users&error=Failed to create user");
        }
    }
    
    private void updateUser(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, IOException {
        User user = new User();
        user.setUserId(Integer.parseInt(request.getParameter("userId")));
        user.setEmail(request.getParameter("email"));
        user.setFullName(request.getParameter("fullName"));
        user.setActive(Boolean.parseBoolean(request.getParameter("isActive")));
        
        userDAO.updateUser(user);
        response.sendRedirect("admin?action=users&message=User updated successfully");
    }
    
    private void deleteUser(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, IOException {
        int userId = Integer.parseInt(request.getParameter("userId"));
        userDAO.deleteUser(userId);
        response.sendRedirect("admin?action=users&message=User deactivated successfully");
    }
    
    private void createCourseAsAdmin(HttpServletRequest request, HttpServletResponse response) 
            throws SQLException, IOException {
        Course course = new Course(
            request.getParameter("courseName"),
            request.getParameter("courseCode"),
            request.getParameter("description"),
            Integer.parseInt(request.getParameter("instructorId")),
            request.getParameter("category"),
            Integer.parseInt(request.getParameter("durationHours"))
        );
        
        boolean success = courseDAO.createCourse(course);
        
        if (success) {
            response.sendRedirect("admin?action=courses&message=Course created successfully");
        } else {
            response.sendRedirect("admin?action=courses&error=Failed to create course");
        }
    }
}

// ProgressServlet.java
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import java.io.IOException;
import java.sql.*;

@WebServlet("/progress")
public class ProgressServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        int studentId = (int) session.getAttribute("userId");
        int materialId = Integer.parseInt(request.getParameter("materialId"));
        int enrollmentId = Integer.parseInt(request.getParameter("enrollmentId"));
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Mark material as completed
            String insertSql = "INSERT INTO progress_tracking (enrollment_id, material_id, is_completed, completion_date) " +
                             "VALUES (?, ?, TRUE, NOW()) " +
                             "ON DUPLICATE KEY UPDATE is_completed = TRUE, completion_date = NOW()";
            
            try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                stmt.setInt(1, enrollmentId);
                stmt.setInt(2, materialId);
                stmt.executeUpdate();
            }
            
            // Update overall progress percentage
            String progressSql = "SELECT " +
                               "(SELECT COUNT(*) FROM progress_tracking WHERE enrollment_id = ? AND is_completed = TRUE) * 100.0 / " +
                               "(SELECT COUNT(*) FROM course_materials cm " +
                               "JOIN enrollments e ON cm.course_id = e.course_id " +
                               "WHERE e.enrollment_id = ?) as percentage";
            
            try (PreparedStatement stmt = conn.prepareStatement(progressSql)) {
                stmt.setInt(1, enrollmentId);
                stmt.setInt(2, enrollmentId);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    double percentage = rs.getDouble("percentage");
                    
                    String updateSql = "UPDATE enrollments SET completion_percentage = ? WHERE enrollment_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setDouble(1, percentage);
                        updateStmt.setInt(2, enrollmentId);
                        updateStmt.executeUpdate();
                    }
                    
                    response.setContentType("application/json");
                    response.getWriter().write("{\"success\": true, \"percentage\": " + percentage + "}");
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\": false, \"error\": \"Database error\"}");
        }
    }
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        int enrollmentId = Integer.parseInt(request.getParameter("enrollmentId"));
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT cm.material_id, cm.material_title, cm.material_type, " +
                        "pt.is_completed, pt.completion_date " +
                        "FROM course_materials cm " +
                        "LEFT JOIN progress_tracking pt ON cm.material_id = pt.material_id AND pt.enrollment_id = ? " +
                        "JOIN enrollments e ON cm.course_id = e.course_id " +
                        "WHERE e.enrollment_id = ? " +
                        "ORDER BY cm.order_sequence";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, enrollmentId);
                stmt.setInt(2, enrollmentId);
                ResultSet rs = stmt.executeQuery();
                
                request.setAttribute("progressData", rs);
                request.getRequestDispatcher("progress-details.jsp").forward(request, response);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Database error", e);
        }
    }
}