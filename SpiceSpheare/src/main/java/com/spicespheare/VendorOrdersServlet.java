package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/VendorOrders")
public class VendorOrdersServlet extends HttpServlet {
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

        out.println("<html><head><title>All Orders</title></head><body>");
        out.println("<h1>All Orders</h1>");
        out.println("<a href='adminHome'>Home</a><br><br>");

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, dbUser, dbPass)) {

                String sql = "SELECT o.order_id, o.users_id, o.total_amount, o.status, o.payment_method, "
                           + "oi.p_name, oi.p_price, oi.p_quantity, oi.total_amount AS item_total "
                           + "FROM orders o "
                           + "JOIN order_items oi ON o.order_id = oi.order_id "
                           + "ORDER BY o.order_id DESC";

                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    out.println("<table border='1' cellpadding='10'>");
                    out.println("<tr><th>Order ID</th><th>User ID</th><th>Product</th><th>Price</th>"
                              + "<th>Quantity</th><th>Total Item</th><th>Order Total</th><th>Status</th><th>Payment</th></tr>");

                    while (rs.next()) {
                        out.println("<tr>");
                        out.println("<td>" + rs.getInt("order_id") + "</td>");
                        out.println("<td>" + rs.getInt("users_id") + "</td>");
                        out.println("<td>" + rs.getString("p_name") + "</td>");
                        out.println("<td>₹" + rs.getDouble("p_price") + "</td>");
                        out.println("<td>" + rs.getInt("p_quantity") + "</td>");
                        out.println("<td>₹" + rs.getDouble("item_total") + "</td>");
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
