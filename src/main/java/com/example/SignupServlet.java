import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;

public class SignupServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        // Hash password
        String hashed = BCrypt.hashpw(password, BCrypt.gensalt());

        Connection con = null;
        PreparedStatement ps = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            // ✅ YOUR DB CREDENTIALS
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/portfolio",
                "root",
                "admin@123"
            );

            ps = con.prepareStatement(
                "INSERT INTO users(name,email,password_hash) VALUES(?,?,?)"
            );

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hashed);

            ps.executeUpdate();

            // Redirect after success
            resp.sendRedirect("index.html");

        } catch(Exception e){
            e.printStackTrace();
            resp.getWriter().println("Signup Failed!");
        }
        finally {
            try {
                if(ps != null) ps.close();
                if(con != null) con.close();
            } catch(Exception ex){}
        }
    }
}

