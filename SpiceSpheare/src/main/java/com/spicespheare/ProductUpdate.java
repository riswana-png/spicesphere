package com.spicespheare;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/productUpdate")
public class ProductUpdate extends HttpServlet{

	
	private static final long serialVersionUID = 1L;
	
	final String driver = "com.mysql.cj.jdbc.Driver";
	final String url = "jdbc:mysql://localhost:3306/spicespheare?useSSL=false&allowPublicKeyRetrieval=true";
	final String user = "root";
	final String password = "Riswana@123";

	Connection con = null;
	PreparedStatement pst = null;
	ResultSet rs = null;

	RequestDispatcher dis = null;

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		try {
			Class.forName(driver);
			con = DriverManager.getConnection(url, user, password);

			int productId=Integer.parseInt(request.getParameter("productId"));
			String productName = request.getParameter("productName").toUpperCase().trim();;
			float productPrice = Float.parseFloat(request.getParameter("productPrice"));
			
			pst = con.prepareStatement("update product set p_name=?," + "p_price=? where p_id=?");
			pst.setString(1, productName);
			pst.setFloat(2, productPrice);
			pst.setInt(3, productId);

			pst.executeUpdate();
			con.close();
			dis = request.getRequestDispatcher("products");
			dis.include(request, response);
			
			

		} catch (IOException | SQLException | ClassNotFoundException ex) {
			ex.printStackTrace();
		}

	}
}


