package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/admin")
public class AdminHome extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        try {
            response.setContentType("text/html");
            PrintWriter out = response.getWriter();

            HttpSession session = request.getSession(false);
            String name = (String) session.getAttribute("user");

            out.println("<html>");
            out.println("<head>");
            out.println("<title>Admin Dashboard</title>");
            out.println("<style>");

            // 🌟 Global Styles
            out.println("body { margin: 0; font-family: 'Segoe UI', Tahoma, sans-serif; background: #f5f7fa; color: #333; }");
            out.println("h1, h2 { margin: 0; }");
            out.println("a { text-decoration: none; }");

            // 🌟 Sidebar
            out.println(".sidebar { width: 240px; height: 100vh; position: fixed; top: 0; left: 0; ");
            out.println("background: linear-gradient(180deg, #1e3c72, #2a5298); color: white; padding-top: 30px; box-shadow: 2px 0 8px rgba(0,0,0,0.15);} ");
            out.println(".sidebar h2 { text-align: center; margin-bottom: 40px; font-size: 22px; letter-spacing: 1px; }");
            out.println(".sidebar a { display: block; padding: 14px 20px; color: white; font-size: 16px; transition: 0.3s; border-left: 3px solid transparent; }");
            out.println(".sidebar a:hover { background: rgba(255,255,255,0.15); border-left: 3px solid #ffd700; padding-left: 25px; }");

            // 🌟 Main Content
            out.println(".main { margin-left: 240px; padding: 30px; }");
            out.println(".main h1 { color: #2c3e50; margin-bottom: 20px; font-size: 28px; }");

            // 🌟 Cards
            out.println(".card { background: white; padding: 20px; border-radius: 12px; box-shadow: 0 6px 16px rgba(0,0,0,0.1); max-width: 400px; transition: transform 0.3s, box-shadow 0.3s; }");
            out.println(".card:hover { transform: translateY(-5px); box-shadow: 0 12px 20px rgba(0,0,0,0.15); }");
            out.println(".card img { width: 100%; height: 220px; object-fit: cover; border-radius: 10px; }");

            out.println("</style>");
            out.println("</head>");

            out.println("<body>");

            // Sidebar Menu
            out.println("<div class='sidebar'>");
            out.println("<h2>Admin Panel</h2>");
            out.println("<a href=''> Home</a>");
            out.println("<a href='ManageUser'> Manage Users</a>");
            out.println("<a href='ManageVendor'> Manage Vendors</a>");
            out.println("<a href='ManageProduct'> Manage Products</a>");
            out.println("<a href='AdminOrders'> Manage Orders</a>");
            out.println("<a href='AdminPayments'> View Payments</a>");
            out.println("<a href='Logout'> Logout</a>");
            out.println("</div>");

            // Main Section
            out.println("<div class='main'>");
            out.println("<h1>Welcome, " + name + " </h1>");
            out.println("<p>Here’s your admin dashboard overview.</p>");

            out.println("<div class='card'>");
            //out.println("<img src='images/OIP%20(2).jpeg' alt='Admin Image'/>");
            out.println("</div>");

            out.println("</div>");

            out.println("</body></html>");
            out.close();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
