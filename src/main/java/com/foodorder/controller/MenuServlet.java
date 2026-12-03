package com.foodorder.controller;

import com.foodorder.dao.CategoryDAO;
import com.foodorder.dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Customer-facing menu, optionally filtered by category. Also the landing page. */
@WebServlet(urlPatterns = {"/menu", ""})
public class MenuServlet extends BaseServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int categoryId = intParam(req, "category", 0);
            req.setAttribute("categories", categoryDAO.findAll());
            req.setAttribute("products", productDAO.findAll(categoryId, true));
            req.setAttribute("selectedCategory", categoryId);
            render(req, resp, "customer/menu");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
