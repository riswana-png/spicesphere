package com.spicespheare;

import java.io.IOException;
import java.sql.*;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/Checkout")
public class ProceedToPayment extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false";
    final String dbUser = "root";
    final String dbPass = "Riswana@123";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        String username = (String) session.getAttribute("user");
        int userId = 0;

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, dbUser, dbPass)) {
                String sql = "SELECT users_id FROM users WHERE username = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, username);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            userId = rs.getInt("users_id");
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        @SuppressWarnings("unchecked")
        Map<Integer, AddToCart.CartItem> cart =
                (Map<Integer, AddToCart.CartItem>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            response.sendRedirect("Cart");
            return;
        }

        double grandTotal = 0;

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, dbUser, dbPass)) {
                con.setAutoCommit(false); // start transaction

                // Step 1: Insert into orders
                String insertOrder = "INSERT INTO orders (users_id, total_amount, status, payment_method) VALUES (?, ?, ?, ?)";
                int orderId = 0;
                try (PreparedStatement psOrder = con.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                    for (AddToCart.CartItem item : cart.values()) {
                        grandTotal += item.getTotal();
                    }

                    psOrder.setInt(1, userId);
                    psOrder.setDouble(2, grandTotal);
                    psOrder.setString(3, "Pending");
                    psOrder.setString(4, "Cash on Delivery");
                    psOrder.executeUpdate();

                    try (ResultSet rs = psOrder.getGeneratedKeys()) {
                        if (rs.next()) {
                            orderId = rs.getInt(1);
                        }
                    }
                }

                // Step 2: Insert into order_items and update stock
                String insertItem = "INSERT INTO order_items (order_id, p_name, p_price, p_quantity, total_amount) VALUES (?,?,?,?,?)";
                String updateStock = "UPDATE product SET p_quantity = p_quantity - ? WHERE p_id = ? AND p_quantity >= ?";

                try (PreparedStatement psItem = con.prepareStatement(insertItem);
                     PreparedStatement psStock = con.prepareStatement(updateStock)) {

                    for (Map.Entry<Integer, AddToCart.CartItem> entry : cart.entrySet()) {
                        int productId = entry.getKey();                 // use key as productId
                        AddToCart.CartItem item = entry.getValue();

                        // Insert order item
                        psItem.setInt(1, orderId);
                        psItem.setString(2, item.getName());
                        psItem.setDouble(3, item.getPrice());
                        psItem.setInt(4, item.getQuantity());
                        psItem.setDouble(5, item.getTotal());
                        psItem.addBatch();

                        // Update stock
                        psStock.setInt(1, item.getQuantity());
                        psStock.setInt(2, productId);        // productId from Map key
                        psStock.setInt(3, item.getQuantity());
                        int updated = psStock.executeUpdate();
                        if (updated == 0) { // stock insufficient
                            con.rollback();
                            response.getWriter().println("<h3>Failed: Not enough stock for " + item.getName() + "</h3>");
                            return;
                        }
                    }
                    psItem.executeBatch();
                }

                con.commit(); // commit transaction
                session.removeAttribute("cart"); // clear cart
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Confirmation page
        response.setContentType("text/html");
        response.getWriter().println("<html><body>");
        response.getWriter().println("<h2>Order Placed Successfully!</h2>");
        response.getWriter().println("<p>Your payment method: <b>Cash on Delivery</b></p>");
        response.getWriter().println("<p>Total Amount: <b>" + grandTotal + "</b></p>");
        response.getWriter().println("<a href='ViewProduct'>Continue Shopping</a>");
        response.getWriter().println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
