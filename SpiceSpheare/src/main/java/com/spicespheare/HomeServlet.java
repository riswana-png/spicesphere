package com.spicespheare;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/home")   // servlet path for home
public class HomeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Spicespheare - Home</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin:0; }");
        out.println("nav { background:#333; padding:10px; }");
        out.println("nav a { color:white; margin:0 15px; text-decoration:none; font-weight:bold; }");
        out.println("nav a:hover { text-decoration:underline; }");
        out.println(".container { padding:20px; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");

        // Navbar with Spicespheare title linking to /home
        out.println("<nav>");
        out.println("<a href='home'>Spicespheare</a>");
        out.println("<a href='login'>Login</a>");
        out.println("<a href='register'>Register</a>");
        out.println("</nav>");

        // Main content
        out.println("<div class='container'>");
        out.println("<h1>Welcome to Spicespheare </h1>");
        out.println("<p>This is your servlet-based home page.</p>");
        out.println("</div>");

        out.println("</body>");
        out.println("</html>");
    }
}
