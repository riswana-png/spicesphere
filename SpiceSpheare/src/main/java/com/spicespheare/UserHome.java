package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/user")
public class UserHome extends HttpServlet {
    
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

            if (session == null || session.getAttribute("user") == null) {
                response.sendRedirect("login");
                return;
            }

            String name = (String) session.getAttribute("user");

            out.println("<html>");
            out.println("<head>");
            out.println("<title>User Dashboard</title>");
            out.println("<link rel='stylesheet' href='userhome.css'>");
            out.println("</head>");
            out.println("<body>");

            // Navbar
            out.println("<nav class='navbar'>");
            out.println("<div class='logo'>SpiceSphere</div>");
            out.println("<div class='menu'>");
            out.println("<a href='home'>Home</a>");
            out.println("<a href='ViewProduct'>Products</a>");
            out.println("<a href='AddToCart'>My Cart</a>");
            out.println("<a href='Orders'>Orders</a>");
            out.println("<a href='Payments'>Payments</a>");
            out.println("<a href='Logout'>Logout</a>");
            out.println("</div>");
            out.println("</nav>");

            // Welcome Section
            out.println("<div class='welcome'>");
            out.println("<h1>Welcome, " + name + " </h1>");
            out.println("<p>Explore our fresh spices and manage your account.</p>");
            out.println("</div>");

            // Card Section
            out.println("<div class='dashboard-cards'>");

            out.println("<div class='card'><h3> View Products</h3><p>Browse and buy spices.</p></div>");
            out.println("<div class='card'><h3> My Cart</h3><p>View and manage your cart.</p></div>");
            out.println("<div class='card'><h3> My Orders</h3><p>Track your past and current orders.</p></div>");
            out.println("<div class='card'><h3> My Payments</h3><p>Check your payment history.</p></div>");

            out.println("</div>");

            out.println("<footer>");
            out.println("<p>© 2025 SpiceSphere — All Rights Reserved</p>");
            out.println("</footer>");

            out.println("</body></html>");
            
            out.close();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
