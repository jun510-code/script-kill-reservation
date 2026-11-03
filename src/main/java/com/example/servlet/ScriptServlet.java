package com.example.servlet;

import com.example.model.Script;
import com.example.dao.ScriptDAO;
import com.example.dao.ReviewDAO;
import com.example.model.Review;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/script")
public class ScriptServlet extends HttpServlet {
    private ScriptDAO scriptDAO = new ScriptDAO();
    private ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("list".equals(action) || action == null) {
            List<Script> list = scriptDAO.findAll();
            req.setAttribute("list", list);
            req.getRequestDispatcher("/script_list.jsp").forward(req, resp);
        } else if ("detail".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            Script s = scriptDAO.findById(id);
            List<Review> reviews = reviewDAO.findByScriptId(id);
            req.setAttribute("script", s);
            req.setAttribute("reviews", reviews);
            req.getRequestDispatcher("/script_detail.jsp").forward(req, resp);
        } else if ("add".equals(action)) {
            req.getRequestDispatcher("/script_add.jsp").forward(req, resp);
        } else if ("delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            scriptDAO.delete(id);
            resp.sendRedirect(req.getContextPath() + "/script?action=list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("add".equals(action)) {
            Script s = new Script();
            s.setName(req.getParameter("name"));
            s.setType(req.getParameter("type"));
            s.setPlayerCount(Integer.parseInt(req.getParameter("playerCount")));
            s.setDifficulty(Integer.parseInt(req.getParameter("difficulty")));
            s.setPrice(new BigDecimal(req.getParameter("price")));
            s.setDescription(req.getParameter("description"));
            scriptDAO.add(s);
            resp.sendRedirect(req.getContextPath() + "/script?action=list");
        }
    }
}
