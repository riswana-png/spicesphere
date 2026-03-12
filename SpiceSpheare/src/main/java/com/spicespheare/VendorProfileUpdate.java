package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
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

@WebServlet("/VendorProfileUpdate")
public class VendorProfileUpdate extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false&allowPublicKeyRetrieval=true";
    final String dbUser = "root";
    final String dbPassword = "Riswana@123";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        String vendorId = (String) session.getAttribute("vendorId");
       

        // Form values
        String name = request.getParameter("name");
        String shopName = request.getParameter("shopName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String password = request.getParameter("password");

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, dbUser, dbPassword)) {

                // 👉 Update if form submitted
                if (name != null) {
                    String updateSql = "UPDATE vendor SET owner_name=?, shop_name=?, email=?, contact_no=?, Address=?, password=? WHERE vendor_id=?";
                    try (PreparedStatement pst = con.prepareStatement(updateSql)) {
                        pst.setString(1, name);
                        pst.setString(2, shopName);
                        pst.setString(3, email);
                        pst.setString(4, phone);
                        pst.setString(5, address);
                        pst.setString(6, password);
                        pst.setString(7, vendorId);

                        int rows = pst.executeUpdate();
                        if (rows > 0) {
                            out.println("<p style='color:green;'>✅ Profile updated successfully!</p>");
                        } else {
                            out.println("<p style='color:red;'>❌ Update failed!</p>");
                        }
                    }
                }

                // 👉 Always fetch current vendor details
                String sql = "SELECT * FROM vendor WHERE vendor_id=?";
                try (PreparedStatement pst2 = con.prepareStatement(sql)) {
                    pst2.setString(1, vendorId);
                    try (ResultSet rs = pst2.executeQuery()) {

                        out.println("<html><head><title>Vendor Profile</title></head><body>");
                        out.println("<h2>Vendor Profile Update</h2>");

                        if (rs.next()) {
                            // Edit Form
                            out.println("<form action='VendorProfileUpdate' method='post'>");
                            out.println("Name: <input type='text' name='name' value='" + rs.getString("owner_name") + "'><br><br>");
                            out.println("Shop Name: <input type='text' name='shopName' value='" + rs.getString("shop_name") + "'><br><br>");
                            out.println("Email: <input type='email' name='email' value='" + rs.getString("email") + "'><br><br>");
                            out.println("Phone: <input type='text' name='phone' value='" + rs.getString("contact_no") + "'><br><br>");
                            out.println("Address: <input type='text' name='address' value='" + rs.getString("Address") + "'><br><br>");
                            out.println("Password: <input type='password' name='password' value='" + rs.getString("password") + "'><br><br>");
                            out.println("<input type='submit' value='Update'>");
                            out.println("</form><hr>");

                            // Display Table
                            out.println("<h3>Current Vendor Details</h3>");
                            out.println("<table border='1' cellpadding='5'>");
                            out.println("<tr><th>Owner Name</th><th>Shop Name</th><th>Email</th><th>Phone</th><th>Address</th></tr>");
                            out.println("<tr>");
                            out.println("<td>" + rs.getString("owner_name") + "</td>");
                            out.println("<td>" + rs.getString("shop_name") + "</td>");
                            out.println("<td>" + rs.getString("email") + "</td>");
                            out.println("<td>" + rs.getString("contact_no") + "</td>");
                            out.println("<td>" + rs.getString("Address") + "</td>");
                            out.println("</tr>");
                            out.println("</table>");
                        } else {
                            out.println("<p>No vendor record found!</p>");
                        }

                        out.println("<br><a href='vendor'>Back to Home</a>");
                        out.println("</body></html>");
                    }
                }
            }

        } catch (Exception e) {
            out.println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
            e.printStackTrace();
        }
    }
}
