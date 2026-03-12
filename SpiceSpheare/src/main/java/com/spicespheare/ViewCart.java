package com.spicespheare;

import java.io.IOException;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/Cart")
public class ViewCart extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        @SuppressWarnings("unchecked")
        Map<Integer, AddToCart.CartItem> cart =
                (Map<Integer, AddToCart.CartItem>) session.getAttribute("cart");

        response.setContentType("text/html");
        response.getWriter().println("<html><body>");
        response.getWriter().println("<h2>Your Shopping Cart</h2>");

        if (cart == null || cart.isEmpty()) {
            response.getWriter().println("<p>Your cart is empty.</p>");
            response.getWriter().println("<a href='ViewProduct'>Continue Shopping</a>");
        } else {
            double grandTotal = 0;

            response.getWriter().println("<table border='1' cellpadding='10'>");
            response.getWriter().println("<tr><th>Product</th><th>Price</th><th>Quantity</th><th>Total</th></tr>");

            for (AddToCart.CartItem item : cart.values()) {
                double total = item.getTotal();
                grandTotal += total;

                response.getWriter().println("<tr>");
                response.getWriter().println("<td>" + item.getName() + "</td>");
                response.getWriter().println("<td>" + item.getPrice() + "</td>");
                response.getWriter().println("<td>" + item.getQuantity() + "</td>");
                response.getWriter().println("<td>" + total + "</td>");
                response.getWriter().println("</tr>");
            }

            response.getWriter().println("</table>");
            response.getWriter().println("<h3>Grand Total: " + grandTotal + "</h3>");

            response.getWriter().println("<a href='ViewProduct'>Continue Shopping</a> | ");
            response.getWriter().println("<a href='Checkout'>Proceed to Payment</a>");
        }

        response.getWriter().println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);  // same for POST
    }
}
