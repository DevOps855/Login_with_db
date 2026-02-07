package com.anant;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;

public class LoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/portfolio",
                "root",
                "admin@123"
            );

            PreparedStatement ps = con.prepareStatement(
                "SELECT password_hash FROM users WHERE email=?"
            );

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {

                String storedHash = rs.getString("password_hash");

                // Compare password with hash
                if(BCrypt.checkpw(password, storedHash)) {

                    // ✅ SUCCESS → go home
                    resp.sendRedirect(req.getContextPath() + "/home.html");

                } else {
                    // ❌ Wrong password
                    resp.getWriter().println("Invalid Password");
                }

            } else {
                // ❌ Email not found
                resp.getWriter().println("User not found");
            }

        } catch(Exception e){
            e.printStackTrace();
        }
    }
}

