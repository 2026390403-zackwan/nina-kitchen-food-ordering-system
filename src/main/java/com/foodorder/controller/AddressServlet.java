package com.foodorder.controller;

import com.foodorder.dao.AddressDAO;
import com.foodorder.model.Address;
import com.foodorder.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/addresses")
public class AddressServlet extends BaseServlet {

    private final AddressDAO addressDAO = new AddressDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        try {
            req.setAttribute("addresses", addressDAO.findByUser(user.getUserId()));
            render(req, resp, "customer/addresses");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        try {
            if ("delete".equals(str(req, "action"))) {
                addressDAO.delete(intParam(req, "addressId", 0), user.getUserId());
                flash(req, "success", "Address removed.");
            } else {
                Address a = new Address();
                a.setUserId(user.getUserId());
                a.setCountry(str(req, "country"));
                a.setStreet(str(req, "street"));
                a.setCity(str(req, "city"));
                a.setState(str(req, "state"));
                a.setPostalCode(str(req, "postalCode"));
                if (a.getCountry().isEmpty() || a.getStreet().isEmpty() || a.getCity().isEmpty()
                        || a.getState().isEmpty() || a.getPostalCode().isEmpty()) {
                    flash(req, "error", "All address fields are required.");
                } else {
                    addressDAO.insert(a);
                    flash(req, "success", "Address saved.");
                }
            }
        } catch (SQLException e) {
            // An address used by an existing order cannot be deleted (FK from ORDER).
            flash(req, "error", "Could not update the address. It may be used by an existing order.");
        }
        redirect(req, resp, req.getParameter("next") != null && "checkout".equals(req.getParameter("next"))
                ? "/checkout" : "/addresses");
    }
}
