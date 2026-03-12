package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/Orders")
public class ViewOrder extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final String DB_URL = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false";
    private final String DB_USER = "root";
    private final String DB_PASSWORD = "Riswana@123";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        String username = (String) session.getAttribute("user");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>My Orders</title></head><body>");
        out.println("<h2>My Orders</h2>");
        out.println("<a href='user'>Back to Dashboard</a><br><br>");
        out.println("<table border='1' cellpadding='5' cellspacing='0'>");
        out.println("<tr><th>Order ID</th><th>USER ID</th><th>Total Price</th><th>Status</th><th>PAYMENT_</th></tr>");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            // Use correct column name: users_id
            String userIdQuery = "SELECT users_id FROM users WHERE username = ?";
            PreparedStatement ps1 = conn.prepareStatement(userIdQuery);
            ps1.setString(1, username);
            ResultSet rs1 = ps1.executeQuery();

            int userId = 0;
            if (rs1.next()) {
                userId = rs1.getInt("users_id");
            }
            rs1.close();
            ps1.close();

            if (userId != 0) {
                String sql = "SELECT * FROM orders WHERE users_id = ?";
                PreparedStatement ps2 = conn.prepareStatement(sql);
                ps2.setInt(1, userId);
                ResultSet rs2 = ps2.executeQuery();

                while (rs2.next()) {
                    out.println("<tr>");
                    out.println("<td>" + rs2.getInt("order_id") + "</td>");
                    out.println("<td>" + rs2.getString("users_id") + "</td>");
                    
                    out.println("<td>" + rs2.getDouble("total_price") + "</td>");
                    out.println("<td>" + (rs2.getString("status") != null ? rs2.getString("status") : "pending") + "</td>");
                    out.println("<td>" + rs2.getDate("payment_method") + "</td>");
                    out.println("</tr>");
                }

                rs2.close();
                ps2.close();
            }

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<tr><td colspan='6'>Error retrieving orders.</td></tr>");
        }

        out.println("</table>");
        out.println("</body></html>");
        out.close();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
