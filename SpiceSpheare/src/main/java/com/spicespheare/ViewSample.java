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
@WebServlet("/viewSamples")
public class ViewSample extends HttpServlet {

    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false";

    final String user = "root";
    final String password = "Riswana@123";

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            response.setContentType("text/html");
            PrintWriter out = response.getWriter();

            Class.forName(driver);
            Connection con = DriverManager.getConnection(url, user, password);

            PreparedStatement pst = con.prepareStatement("select * from product");
            ResultSet rs = pst.executeQuery();

            out.println("<html><body>");
            out.println("<h2>Product Samples</h2><br>");
            out.println("<a href='vendor'>Home</a><br>");
            out.println("<table border='1'>");
            out.println("<tr>");
            out.println("<th>SLNO</th>");
            out.println("<th>PRODUCT NAME</th>");
            out.println("<th>PRODUCT PRICE</th>");
            out.println("</tr>");

            int i = 1;
            while (rs.next()) {
                out.println("<tr>");
                out.println("<td>" + i + "</td>");
                out.println("<td>" + rs.getString(2) + "</td>");
                out.println("<td>" + rs.getFloat(3) + "</td>");
                out.println("</tr>");
                i++;
            }
            out.println("</table>");
            out.println("</body></html>");

            con.close();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
