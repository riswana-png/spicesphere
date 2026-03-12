package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/vendor")  // so you can redirect to "vendor" from LoginServlet
public class VendorHome extends HttpServlet {
	
    private static final long serialVersionUID = 1L;
	
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Forward GET requests to doPost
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
                // No session → redirect to login page
                response.sendRedirect("login");  // 👉 change to your actual login page/servlet
                return;
            }

            // ✅ User exists
            String name = (String) session.getAttribute("user");


            out.println("<html><body>");
            out.println("<h1>WELCOME  " + name + "</h1><br><br>");

            
			
			out.println("<a href='viewSamples'>View Samples</a>&nbsp;&nbsp;&nbsp;");
			out.println("<a href='products'>Product Entry</a>&nbsp;&nbsp;&nbsp;");
			out.println("<a href='VendorPayments'>View Invoices</a>&nbsp;&nbsp;&nbsp;");
			out.println("<a href='VendorOrders'>View Orders</a>&nbsp;&nbsp;&nbsp;");
			
			out.println("<a href='Logout'>Logout</a><br><br><br>");


            // Example vendor image
			out.println("<img src='images/cardamom-elaichi-spice-close-up.jpg' style='width:100%; height:100vh; object-fit:cover;' alt='Vendor Image'/>");

            out.println("</body></html>");
			
            out.close();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
