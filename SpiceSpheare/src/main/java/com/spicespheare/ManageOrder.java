package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ManageOrder")
public class ManageOrder extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false";

    final String user = "root";
    final String password = "Riswana@123";

    Connection con = null;
    PreparedStatement pst = null;
    ResultSet rs = null;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<link rel='stylesheet' href='manageuser.css'>");

        out.println("<html>");
        out.println("<head>");
        out.println("<title>Manage Orders</title>");
        out.println("<link rel='stylesheet' href='manageorder.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<nav class='ViewOrdersNav'>");
        out.println("<h1 class='ViewOrdersNavHeading'>View Orders</h1>");
        out.println("<div class='ViewOrdersNavContainer'>");
        out.println("<a href='admin'>Home</a>");
        out.println("</div>");
        out.println("</nav>");
        out.println("<div class='ViewOrdersBodyContainer'>");

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            String sql = "SELECT * FROM orders";  // ✅ make sure your table is named `orders`
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();

            out.println("<table border='1'>");
            out.println("<tr>");
            out.println("<th>Order ID</th>");
            out.println("<th>User ID</th>");
            out.println("<th>Product ID</th>");
            out.println("<th>Quantity</th>");
            out.println("<th>Total Price</th>");
            out.println("<th>Status</th>");
            out.println("<th>Action</th>");
            out.println("</tr>");

            while (rs.next()) {
                int orderId = rs.getInt("order_id");
                int userId = rs.getInt("users_id");
                int productId = rs.getInt("product_id");
                int qty = rs.getInt("quantity");
                double total = rs.getDouble("total_price");
                String status = rs.getString("status");

                out.println("<tr>");
                out.println("<td>" + orderId + "</td>");
                out.println("<td>" + userId + "</td>");
                out.println("<td>" + productId + "</td>");
                out.println("<td>" + qty + "</td>");
                out.println("<td>" + total + "</td>");
                out.println("<td>" + (status != null ? status : "-") + "</td>");
                out.println("<td>");
                out.println("<form method='post' action='ManageOrder'>");
                out.println("<button type='submit' name='orderdel' value='" + orderId + "'>Delete</button>");
                out.println("</form>");
                out.println("</td>");
                out.println("</tr>");
            }

            out.println("</table>");

        } catch (Exception e) {
            out.println("<p>Error: " + e.getMessage() + "</p>");
            e.printStackTrace(out);
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace(out);
            }
        }

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String orderIdStr = request.getParameter("orderdel");

        if (orderIdStr != null && !orderIdStr.isEmpty()) {
            try {
                int orderId = Integer.parseInt(orderIdStr);

                Class.forName(driver);
                con = DriverManager.getConnection(url, user, password);

                pst = con.prepareStatement("DELETE FROM orders WHERE order_id=?");
                pst.setInt(1, orderId);
                pst.executeUpdate();

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    if (pst != null) pst.close();
                    if (con != null) con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

            // refresh after delete
            response.sendRedirect("ManageOrder");
        }
    }
}
