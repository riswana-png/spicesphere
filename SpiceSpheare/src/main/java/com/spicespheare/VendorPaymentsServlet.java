package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/VendorPayments")
public class VendorPaymentsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false";
    final String dbUser = "root";
    final String dbPass = "Riswana@123";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>Payments</title></head><body>");
        out.println("<h1>All Payments</h1>");
        out.println("<a href='adminHome'>Home</a><br><br>");

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, dbUser, dbPass)) {

                String sql = "SELECT o.order_id, o.users_id, o.total_amount, o.status, o.payment_method "
                           + "FROM orders o "
                           + "ORDER BY o.order_id DESC";

                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    out.println("<table border='1' cellpadding='10'>");
                    out.println("<tr><th>Order ID</th><th>User ID</th><th>Order Total</th><th>Status</th><th>Payment Method</th></tr>");

                    while (rs.next()) {
                        out.println("<tr>");
                        out.println("<td>" + rs.getInt("order_id") + "</td>");
                        out.println("<td>" + rs.getInt("users_id") + "</td>");
                        out.println("<td>₹" + rs.getDouble("total_amount") + "</td>");
                        out.println("<td>" + rs.getString("status") + "</td>");
                        out.println("<td>" + rs.getString("payment_method") + "</td>");
                        out.println("</tr>");
                    }
                    out.println("</table>");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p>Error: " + e.getMessage() + "</p>");
        }

        out.println("</body></html>");
    }
}
