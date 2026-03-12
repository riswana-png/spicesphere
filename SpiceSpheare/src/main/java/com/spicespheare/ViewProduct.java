package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewProduct")
public class ViewProduct extends HttpServlet {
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

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        String name = (String) session.getAttribute("user");

        out.println("<html><head><title>View Product</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 0; padding: 0; background: #f4f6f9; }");
        out.println("header { background: #2c3e50; color: white; padding: 15px; text-align: center; }");
        out.println("header a { color: white; margin: 0 15px; text-decoration: none; font-weight: bold; }");
        out.println("header a:hover { text-decoration: underline; }");
        out.println(".container { padding: 20px; }");
        out.println("h2 { color: #2c3e50; margin-bottom: 20px; }");

        // Product table styles
        out.println("table { width: 100%; border-collapse: collapse; background: white; box-shadow: 0 4px 8px rgba(0,0,0,0.1); border-radius: 8px; overflow: hidden; }");
        out.println("th, td { padding: 12px 15px; text-align: center; }");
        out.println("th { background: #34495e; color: white; }");
        out.println("tr:nth-child(even) { background: #f2f2f2; }");
        out.println("tr:hover { background: #dfe6e9; }");

        // Buttons
        out.println("input[type='submit'] { background: #27ae60; color: white; border: none; padding: 6px 12px; cursor: pointer; border-radius: 5px; transition: background 0.3s; }");
        out.println("input[type='submit']:hover { background: #219150; }");
        out.println("input[type='number'] { padding: 5px; border-radius: 5px; border: 1px solid #ccc; text-align: center; }");

        out.println("</style></head><body>");

        // Header
        out.println("<header>");
        out.println("<h1>Welcome, " + name + "!</h1>");
        out.println("<a href='user'>Home</a>");
        out.println("<a href='Logout'>Logout</a>");
        out.println("</header>");

        out.println("<div class='container'>");
        out.println("<h2>Available Products</h2>");

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, dbUser, dbPass);

            String sql = "SELECT p_id, p_name, p_price, p_status, p_quantity FROM product";
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            out.println("<table>");
            out.println("<tr><th>ID</th><th>Name</th><th>Price</th><th>Status</th><th>Available Quantity</th><th>Action</th></tr>");

            while (rs.next()) {
                int id = rs.getInt("p_id");
                String pname = rs.getString("p_name");
                double price = rs.getDouble("p_price");
                String status = rs.getString("p_status");
                int availableQty = rs.getInt("p_quantity");

                out.println("<tr>");
                out.println("<td>" + id + "</td>");
                out.println("<td>" + pname + "</td>");
                out.println("<td>₹" + price + "</td>");
                out.println("<td>" + (status != null ? status : "N/A") + "</td>");
                out.println("<td>" + availableQty + "</td>");

                out.println("<td>");
                if (availableQty > 0) {
                    out.println("<form action='AddToCart' method='post'>");
                    out.println("<input type='hidden' name='productId' value='" + id + "'/>");
                    out.println("<input type='number' name='quantity' value='1' min='1' max='" + availableQty + "' required/>");
                    out.println("<input type='submit' value='Add to Cart'/>");
                    out.println("</form>");
                } else {
                    out.println("<span style='color:red; font-weight:bold;'>Out of Stock</span>");
                }
                out.println("</td>");
                out.println("</tr>");
            }

            out.println("</table>");

        } catch (Exception e) {
            out.println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (con != null) con.close(); } catch (Exception e) { e.printStackTrace(); }
        }

        out.println("</div></body></html>");
        out.close();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
