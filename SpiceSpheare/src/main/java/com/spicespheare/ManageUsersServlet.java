package com.spicespheare;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/manageUsers")
public class ManageUsersServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/spicespheare", "root", "Riswana@123"
        );
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>Manage Users</title></head><body>");
        out.println("<h2>Manage Users</h2>");
        out.println("<table border='1' cellpadding='8'>");
        out.println("<tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Actions</th></tr>");

        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users")) {

            while (rs.next()) {
                int id = rs.getInt("users_id");
                String name = rs.getString("username");
                String email = rs.getString("email");
                String role = rs.getString("phonenum");
                String status = rs.getString("user_role");

                out.println("<tr>");
                out.println("<td>" + id + "</td>");
                out.println("<td>" + name + "</td>");
                out.println("<td>" + email + "</td>");
                out.println("<td>" + role + "</td>");
                out.println("<td>" + status + "</td>");
                out.println("<td>");
                out.println("<form method='post' action='manageUsers'>");
                out.println("<input type='hidden' name='id' value='" + id + "'/>");
                if ("active".equals(status)) {
                    out.println("<button name='action' value='block'>Block</button>");
                } else {
                    out.println("<button name='action' value='unblock'>Unblock</button>");
                }
                if ("pending".equals(status)) {
                    out.println("<button name='action' value='approve'>Approve</button>");
                }
                out.println("<button name='action' value='delete'>Delete</button>");
                out.println("</form>");
                out.println("</td>");
                out.println("</tr>");
            }
        } catch (Exception e) {
            e.printStackTrace(out);
        }

        out.println("</table>");
        out.println("</body></html>");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String action = request.getParameter("action");

        try (Connection con = getConnection()) {
            PreparedStatement ps = null;

            switch (action) {
                case "block":
                    ps = con.prepareStatement("UPDATE users SET status='blocked' WHERE user_id=?");
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    break;
                case "unblock":
                case "approve":
                    ps = con.prepareStatement("UPDATE users SET status='active' WHERE user_id=?");
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    break;
                case "delete":
                    ps = con.prepareStatement("DELETE FROM users WHERE user_id=?");
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.sendRedirect("manageUsers"); // reload table
    }
}
