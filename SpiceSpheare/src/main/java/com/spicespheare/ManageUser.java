package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ManageUser")
public class ManageUser extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false";
    final String user = "root";
    final String password = "Riswana@123";

    Connection con = null;
    PreparedStatement pst = null;
    ResultSet rs = null;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<link rel='stylesheet' href='manageuser.css'>");

        out.println("<html>");
        out.println("<head>");
        out.println("<title>Manage Users</title>");
        out.println("<link rel='stylesheet' href='manageuser.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<nav class='ViewCandidatesNav'>");
        out.println("<h1 class='ViewCandidatesNavHeading'>View Users</h1>");
        out.println("<div class='ViewCandidatesNavContainer'>");
        out.println("<a href='admin'>Home</a>");
        out.println("</div>");
        out.println("</nav>");
        out.println("<div class='ViewCandidatesBodyContainer'>");

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            String sql = "SELECT * FROM users";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();

            out.println("<table border='1'>");
            out.println("<tr>");
            out.println("<th>User ID</th>");
            out.println("<th>Name</th>");
            out.println("<th>Email</th>");
            out.println("<th>Phone Number</th>");
            out.println("<th>Action</th>");
            out.println("</tr>");

            while (rs.next()) {
                int userid = rs.getInt("users_id");   // check your DB column name (maybe user_id?)
                String name = rs.getString("username");
                String email = rs.getString("email");
                String phone = rs.getString("phonenum");

                out.println("<tr>");
                out.println("<td>" + userid + "</td>");
                out.println("<td>" + name + "</td>");
                out.println("<td>" + email + "</td>");
                out.println("<td>" + phone + "</td>");
                out.println("<td>");
                out.println("<form method='post' action='ManageUser'>");
                out.println("<button type='submit' name='userdel' value='" + email + "'>Delete</button>");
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

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("userdel");

        if (email != null && !email.isEmpty()) {
            try {
                Class.forName(driver);
                con = DriverManager.getConnection(url, user, password);

                // Delete from users table
                pst = con.prepareStatement("DELETE FROM users WHERE email=?");
                pst.setString(1, email);
                pst.executeUpdate();
                pst.close();

                // Delete from login table (if exists)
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

            // Refresh the page
            response.sendRedirect("ManageUser");
        }
    }
}
