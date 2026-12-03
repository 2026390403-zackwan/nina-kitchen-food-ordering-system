package com.foodorder.util;

import com.foodorder.dao.UserDAO;
import com.foodorder.model.User;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

/**
 * On startup: runs schema.sql (idempotent CREATE ... IF NOT EXISTS) and, if ADMIN_EMAIL / ADMIN_PASSWORD
 * config vars are set and that user doesn't exist yet, creates the first admin account.
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (InputStream in = getClass().getResourceAsStream("/schema.sql");
             Connection c = DBUtil.getConnection();
             Statement st = c.createStatement()) {
            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String stmt : script.split(";")) {
                if (!stmt.isBlank()) st.execute(stmt);
            }

            String email = System.getenv("ADMIN_EMAIL");
            String password = System.getenv("ADMIN_PASSWORD");
            if (email != null && !email.isBlank() && password != null && password.length() >= 8) {
                UserDAO dao = new UserDAO();
                if (dao.findByEmail(email) == null) {
                    User admin = new User();
                    admin.setUserEmail(email);
                    admin.setUserName("Administrator");
                    admin.setUserRole("ADMIN");
                    admin.setPasswordHash(PasswordUtil.hash(password));
                    dao.insert(admin);
                    sce.getServletContext().log("Created initial admin account " + email);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Database initialisation failed", e);
        }
    }
}
