package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ManageProduct")
public class ManageProduct extends HttpServlet {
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
        out.println("<title>Manage Products</title>");
        out.println("<link rel='stylesheet' href='manageproduct.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<nav class='ViewProductsNav'>");
        out.println("<h1 class='ViewProductsNavHeading'>View Products</h1>");
        out.println("<div class='ViewProductsNavContainer'>");
        out.println("<a href='admin'>Home</a>");
        out.println("</div>");
        out.println("</nav>");
        out.println("<div class='ViewProductsBodyContainer'>");

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            String sql = "SELECT * FROM product";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();

            out.println("<table border='1'>");
            out.println("<tr>");
            out.println("<th>Product ID</th>");
            out.println("<th>Product Name</th>");
            out.println("<th>Price</th>");
            out.println("<th>Status</th>");
            out.println("<th>Action</th>");
            out.println("</tr>");

            while (rs.next()) {
                int pid = rs.getInt("p_id");
                String pname = rs.getString("p_name");
                double price = rs.getDouble("p_price");
                String status = rs.getString("p_status");

                out.println("<tr>");
                out.println("<td>" + pid + "</td>");
                out.println("<td>" + pname + "</td>");
                out.println("<td>" + price + "</td>");
                out.println("<td>" + (status != null ? status : "-") + "</td>");
                out.println("<td>");
                out.println("<form method='post' action='ManageProduct'>");
                out.println("<button type='submit' name='productdel' value='" + pid + "'>Delete</button>");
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

        String pidStr = request.getParameter("productdel");

        if (pidStr != null && !pidStr.isEmpty()) {
            try {
                int pid = Integer.parseInt(pidStr);

                Class.forName(driver);
                con = DriverManager.getConnection(url, user, password);

                pst = con.prepareStatement("DELETE FROM product WHERE p_id=?");
                pst.setInt(1, pid);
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
            response.sendRedirect("ManageProduct");
        }
    }
}
