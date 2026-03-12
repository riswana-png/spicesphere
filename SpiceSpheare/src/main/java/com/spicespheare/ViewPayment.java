package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewPayment")
public class ViewPayment extends HttpServlet {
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

        out.println("<html>");
        out.println("<head>");
        out.println("<title>View Payments</title>");
        out.println("<link rel='stylesheet' href='viewpayment.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<nav class='ViewPaymentsNav'>");
        out.println("<h1 class='ViewPaymentsNavHeading'>Payment Details</h1>");
        out.println("<div class='ViewPaymentsNavContainer'>");
        out.println("<a href='admin'>Home</a>");  // ✅ corrected
        out.println("</div>");

        out.println("</nav>");
        out.println("<div class='ViewPaymentsBodyContainer'>");

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            String sql = "SELECT * FROM payment";
            pst = con.prepareStatement(sql);
            rs = pst.executeQuery();

            out.println("<table border='1'>");
            out.println("<tr>");
            out.println("<th>Payment ID</th>");
            out.println("<th>Order ID</th>");
            out.println("<th>User ID</th>");
            out.println("<th>Amount</th>");
            out.println("<th>Payment Method</th>");
            out.println("<th>Payment Status</th>");
            out.println("</tr>");

            while (rs.next()) {
                int pid = rs.getInt("payment_id");
                int oid = rs.getInt("order_id");
                int uid = rs.getInt("user_id");
                double amt = rs.getDouble("amount");
                String method = rs.getString("payment_method");
                String status = rs.getString("payment_status");

                out.println("<tr>");
                out.println("<td>" + pid + "</td>");
                out.println("<td>" + oid + "</td>");
                out.println("<td>" + uid + "</td>");
                out.println("<td>" + amt + "</td>");
                out.println("<td>" + method + "</td>");
                out.println("<td>" + status + "</td>");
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
}
