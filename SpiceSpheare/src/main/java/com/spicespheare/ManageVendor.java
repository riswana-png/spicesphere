package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ManageVendor")
public class ManageVendor extends HttpServlet {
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
        out.println("<title>Manage Vendors</title>");
        out.println("<link rel='stylesheet' href='managevendor.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<nav class='ViewCandidatesNav'>");
        out.println("<h1 class='ViewCandidatesNavHeading'>View Vendors</h1>");
        out.println("<div class='ViewCandidatesNavContainer'>");
        out.println("<a href='admin'>Home</a>");
        out.println("</div>");
        out.println("</nav>");
        out.println("<div class='ViewCandidatesBodyContainer'>");

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            String sql = "SELECT * FROM vendor";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();

            out.println("<table border='1'>");
            out.println("<tr>");
            out.println("<th>Vendor ID</th>");
            out.println("<th>User ID</th>");
            out.println("<th>Shop Name</th>");
            out.println("<th>Owner Name</th>");
            out.println("<th>Contact No</th>");
            out.println("<th>Address</th>");
            out.println("<th>Email</th>");
            out.println("<th>Action</th>");
            out.println("</tr>");

            while (rs.next()) {
                int vendorid = rs.getInt("vendor_id");
                int userid = rs.getInt("user_id");
                String shop = rs.getString("shop_name");
                String owner = rs.getString("owner_name");
                String contact = rs.getString("contact_no");
                String address = rs.getString("Address");
                String email = rs.getString("email");

                out.println("<tr>");
                out.println("<td>" + vendorid + "</td>");
                out.println("<td>" + userid + "</td>");
                out.println("<td>" + shop + "</td>");
                out.println("<td>" + owner + "</td>");
                out.println("<td>" + contact + "</td>");
                out.println("<td>" + address + "</td>");
                out.println("<td>" + email + "</td>");
                out.println("<td>");
                out.println("<form method='post' action='ManageVendor'>");
                out.println("<button type='submit' name='vendordel' value='" + email + "'>Delete</button>");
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

        String email = request.getParameter("vendordel");

        if (email != null && !email.isEmpty()) {
            try {
                Class.forName(driver);
                con = DriverManager.getConnection(url, user, password);

                // delete vendor by email
                pst = con.prepareStatement("DELETE FROM vendor WHERE email=?");
                pst.setString(1, email);
                pst.executeUpdate();
                pst.close();

                // optional: delete from login also if linked
                pst = con.prepareStatement("DELETE FROM login WHERE email=?");
                pst.setString(1, email);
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

            response.sendRedirect("ManageVendor");
        }
    }
}
