    package com.ams.controller;

    import com.ams.dao.impl.UserDAOImpl;
    import com.ams.model.User;
    import com.ams.service.EmailService;
    import com.ams.service.UserService;
    import com.ams.service.impl.EmailServiceImpl;
    import com.ams.service.impl.UserServiceImpl;

    import jakarta.servlet.ServletException;
    import jakarta.servlet.annotation.WebServlet;
    import jakarta.servlet.http.HttpServlet;
    import jakarta.servlet.http.HttpServletRequest;
    import jakarta.servlet.http.HttpServletResponse;
    import java.io.IOException;


    import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
    import org.springframework.security.crypto.password.PasswordEncoder;

    @WebServlet("/user/*")
    public class UserController extends HttpServlet {
        private final UserService userService;
        private final PasswordEncoder passwordEncoder;

        public UserController() {
            // In a real application, use dependency injection
            this.passwordEncoder=new BCryptPasswordEncoder();
            this.userService = new UserServiceImpl(new UserDAOImpl(), new EmailServiceImpl(),passwordEncoder);
        }

        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            String path = request.getPathInfo();

            switch (path) {
                case "/profile":
                    showProfile(request, response);
                    break;
                case "/change-password":
                    showChangePassword(request, response);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        }

        @Override
        protected void doPost(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            String path = request.getPathInfo();

            switch (path) {
                case "/profile":
                    updateProfile(request, response);
                    break;
                case "/change-password":
                    changePassword(request, response);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        }

        private void showProfile(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            User user = (User) request.getSession().getAttribute("user");
            request.setAttribute("user", user);
            request.getRequestDispatcher("/WEB-INF/views/common/profile.jsp").forward(request, response);
        }

        private void updateProfile(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            User user = (User) request.getSession().getAttribute("user");
            user.setFirstName(request.getParameter("firstName"));
            user.setLastName(request.getParameter("lastName"));
            user.setEmail(request.getParameter("email"));

            try {
                userService.updateUser(user);
                request.setAttribute("success", "Profile updated successfully");
            } catch (Exception e) {
                request.setAttribute("error", "Failed to update profile: " + e.getMessage());
            }

            request.getRequestDispatcher("/WEB-INF/views/common/profile.jsp").forward(request, response);
        }

        private void showChangePassword(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            request.getRequestDispatcher("/WEB-INF/views/common/change-password.jsp").forward(request, response);
        }

        private void changePassword(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            User user = (User) request.getSession().getAttribute("user");
            String newPassword = request.getParameter("newPassword");

            try {
                userService.updatePassword(user, newPassword);
                request.setAttribute("success", "Password changed successfully");
            } catch (Exception e) {
                request.setAttribute("error", "Failed to change password: " + e.getMessage());
            }

            request.getRequestDispatcher("/WEB-INF/views/common/change-password.jsp").forward(request, response);
        }
    }