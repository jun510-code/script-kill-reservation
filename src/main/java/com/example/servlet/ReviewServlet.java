package com.example.servlet;

import com.example.model.Review;
import com.example.model.User;
import com.example.dao.ReviewDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/review")
public class ReviewServlet extends HttpServlet {
    private ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("all".equals(action)) {
            List<Review> list = reviewDAO.findAll();
            req.setAttribute("list", list);
            req.getRequestDispatcher("/review_admin.jsp").forward(req, resp);
        } else if ("add".equals(action)) {
            HttpSession session = req.getSession();
            User user = (User) session.getAttribute("user");
            if (user == null) {
                resp.sendRedirect(req.getContextPath() + "/login.jsp");
                return;
            }
            int scriptId = Integer.parseInt(req.getParameter("scriptId"));
            int score = Integer.parseInt(req.getParameter("score"));
            String content = req.getParameter("content");

            Review r = new Review();
            r.setUserId(user.getId());
            r.setScriptId(scriptId);
            r.setScore(score);
            r.setContent(content);
            reviewDAO.add(r);
            resp.sendRedirect(req.getContextPath() + "/script?action=detail&id=" + scriptId);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
