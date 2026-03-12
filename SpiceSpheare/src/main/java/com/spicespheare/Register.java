package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/register")
public class Register extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    final String dbUser = "root";
    final String dbPassword = "Riswana@123";

    Connection con = null;
    PreparedStatement pst = null;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("register.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String phonenum = request.getParameter("phonenum");
        String pass = request.getParameter("password");
        String cnfpass = request.getParameter("cnfpassword");
        String role = request.getParameter("role");  // <-- from form

        if (!pass.equals(cnfpass)) {
            out.println("<h3 style='color:red;'>Passwords do not match!</h3>");
            return;
        }

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, dbUser, dbPassword);

            // Fix: use column name user_role (same as your DB)
            String sql = "INSERT INTO users (username, email, phonenum, password, user_role) VALUES (?, ?, ?, ?, ?)";
            pst = con.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, email);
            pst.setString(3, phonenum);
            pst.setString(4, pass);
            pst.setString(5, role);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                out.println("<h3 style='color:green;'>Registration successful as " + role +
                            "! <a href='login'>Login here</a></h3>");
            } else {
                out.println("<h3 style='color:red;'>Registration failed. Try again.</h3>");
            }

        } catch (Exception e) {
            out.println("<h3 style='color:red;'>Error: " + e.getMessage() + "</h3>");
            e.printStackTrace(out);
        } finally {
            try {
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace(out);
            }
        }
    }
}
