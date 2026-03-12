package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Serializable;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AddToCart")
public class AddToCart extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false";
    final String dbUser = "root";
    final String dbPass = "Riswana@123";

    // ✅ Cart item class implements Serializable
    public static class CartItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private String name;
        private double price;
        private int quantity;

        public CartItem(String name, double price, int quantity) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        public String getName() { return name; }
        public double getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public double getTotal() { return price * quantity; }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Redirect if not logged in
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        String productIdStr = request.getParameter("productId");
        String quantityStr = request.getParameter("quantity");

        if (productIdStr == null || productIdStr.isEmpty()) {
            response.sendRedirect("ViewProduct");
            return;
        }

        int productId = Integer.parseInt(productIdStr);
        int quantity = 1;

        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity < 1) quantity = 1;
        } catch (NumberFormatException e) {
            quantity = 1;
        }

        // Retrieve or initialize cart
        @SuppressWarnings("unchecked")
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();

        String productName = "";
        double productPrice = 0.0;

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, dbUser, dbPass)) {
                String sql = "SELECT p_name, p_price FROM product WHERE p_id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            productName = rs.getString("p_name");
                            productPrice = rs.getDouble("p_price");

                            if (cart.containsKey(productId)) {
                                CartItem item = cart.get(productId);
                                item.setQuantity(item.getQuantity() + quantity);
                            } else {
                                CartItem item = new CartItem(productName, productPrice, quantity);
                                cart.put(productId, item);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Save cart to session
        session.setAttribute("cart", cart);

        // Generate confirmation page with external CSS
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Added to Cart</title>");
        // Link external CSS (place your style.css inside webapp/css/)
        out.println("<link rel='stylesheet' type='text/css' href='" + request.getContextPath() + "/css/style.css'>");
        out.println("</head>");
        out.println("<body>");

        out.println("<div class='container'>");
        out.println("<h2>Product Added to Cart</h2>");
        out.println("<div class='cart-message'>");
        out.println("<p><strong>" + productName + "</strong> (" + quantity + " pcs) added to cart.</p>");
        out.println("<p>Price per item: ₹" + productPrice + "</p>");
        out.println("<p><strong>Total: ₹" + (productPrice * quantity) + "</strong></p>");
        out.println("</div>");
        out.println("<div class='cart-links'>");
        out.println("<a href='ViewProduct'>Continue Shopping</a> | ");
        out.println("<a href='Cart'>View Cart</a>");
        out.println("</div>");
        out.println("</div>");

        out.println("</body>");
        out.println("</html>");
        out.close();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
