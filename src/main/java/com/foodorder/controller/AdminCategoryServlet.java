package com.foodorder.controller;

import com.foodorder.dao.CategoryDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/categories")
public class AdminCategoryServlet extends BaseServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("categories", categoryDAO.findAll());
            render(req, resp, "admin/categories");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = str(req, "action");
        String name = str(req, "categoryName");
        int id = intParam(req, "categoryId", 0);
        try {
            switch (action) {
                case "add" -> {
                    if (name.isEmpty()) flash(req, "error", "Category name is required.");
                    else {
                        categoryDAO.insert(name);
                        flash(req, "success", "Category added.");
                    }
                }
                case "rename" -> {
                    if (name.isEmpty()) flash(req, "error", "Category name is required.");
                    else {
                        categoryDAO.update(id, name);
                        flash(req, "success", "Category updated.");
                    }
                }
                case "delete" -> {
                    categoryDAO.delete(id);
                    flash(req, "success", "Category deleted.");
                }
                default -> { }
            }
        } catch (SQLException e) {
            // Unique-name or FK (products still in the category) violations.
            flash(req, "error", "Could not save: the name may already exist, or products still use this category.");
        }
        redirect(req, resp, "/admin/categories");
    }
}
