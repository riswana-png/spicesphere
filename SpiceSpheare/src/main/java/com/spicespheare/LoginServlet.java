package com.spicespheare;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false";

    final String dbUser = "root";
    final String dbPass = "Riswana@123";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("index.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        System.out.println("👉 Login attempt: " + username + " / " + password);

        String userName = null;
        String userRole = null;

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, dbUser, dbPass);
                 PreparedStatement pst = con.prepareStatement(
                     "SELECT username, user_role FROM users WHERE username=? AND password=?")) {

                pst.setString(1, username);
                pst.setString(2, password);

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        userName = rs.getString("username");
                        userRole = rs.getString("user_role");
                    }
                }
            }

            System.out.println(" DB result: " + userName + " / " + userRole);

            if (userName != null) {
                HttpSession session = request.getSession();
                session.setAttribute("user", userName);
                session.setAttribute("role", userRole);

                switch (userRole) {
                    case "admin":
                        response.sendRedirect("admin");
                        break;
                    case "vendor":
                        response.sendRedirect("vendor");
                        break;
                    case "customer":
                        response.sendRedirect("user");
                        break;
                    default:
                        response.sendRedirect("noUser.html");
                        break;
                }
            } else {
                response.sendRedirect("index.html");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            response.sendRedirect("error.html");
        }
    }
}
