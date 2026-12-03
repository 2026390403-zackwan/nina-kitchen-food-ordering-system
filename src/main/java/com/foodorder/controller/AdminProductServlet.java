package com.foodorder.controller;

import com.foodorder.dao.CategoryDAO;
import com.foodorder.dao.ProductDAO;
import com.foodorder.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

/** Admin menu management: list, create, edit, delete products. */
@WebServlet("/admin/products")
public class AdminProductServlet extends BaseServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String action = str(req, "action");
            if ("new".equals(action) || "edit".equals(action)) {
                if ("edit".equals(action)) {
                    Product p = productDAO.findById(intParam(req, "id", 0));
                    if (p == null) {
                        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }
                    req.setAttribute("product", p);
                }
                req.setAttribute("categories", categoryDAO.findAll());
                render(req, resp, "admin/product-form");
            } else {
                req.setAttribute("products", productDAO.findAll(0, false));
                render(req, resp, "admin/products");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String action = str(req, "action");
            if ("delete".equals(action)) {
                try {
                    productDAO.delete(intParam(req, "productId", 0));
                    flash(req, "success", "Product deleted.");
                } catch (SQLException e) {
                    flash(req, "error", "This product is part of past orders. Mark it UNAVAILABLE instead.");
                }
                redirect(req, resp, "/admin/products");
                return;
            }

            Product p = new Product();
            p.setProductId(intParam(req, "productId", 0));
            p.setCategoryId(intParam(req, "categoryId", 0));
            p.setProductName(str(req, "productName"));
            p.setProductDescription(str(req, "productDescription"));
            p.setStockQuantity(intParam(req, "stockQuantity", -1));
            p.setAvailabilityStatus("UNAVAILABLE".equals(str(req, "availabilityStatus")) ? "UNAVAILABLE" : "AVAILABLE");
            BigDecimal price = decimalParam(req, "currentUnitPrice");
            p.setCurrentUnitPrice(price);

            if (p.getProductName().isEmpty() || p.getCategoryId() <= 0 || p.getStockQuantity() < 0
                    || price == null || price.signum() < 0) {
                req.setAttribute("error", "Name, category, a non-negative stock and a valid price are required.");
                req.setAttribute("product", p);
                req.setAttribute("categories", categoryDAO.findAll());
                render(req, resp, "admin/product-form");
                return;
            }
            if (p.getProductId() > 0) productDAO.update(p);
            else productDAO.insert(p);
            flash(req, "success", "Product saved.");
            redirect(req, resp, "/admin/products");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
