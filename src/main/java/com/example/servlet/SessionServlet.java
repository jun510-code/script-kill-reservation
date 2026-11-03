package com.example.servlet;

import com.example.model.Session;
import com.example.dao.SessionDAO;
import com.example.dao.ScriptDAO;
import com.example.model.Script;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;

@WebServlet("/session")
public class SessionServlet extends HttpServlet {
    private SessionDAO sessionDAO = new SessionDAO();
    private ScriptDAO scriptDAO = new ScriptDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("list".equals(action) || action == null) {
            List<Session> list = sessionDAO.findAvailable();
            req.setAttribute("list", list);
            req.getRequestDispatcher("/session_list.jsp").forward(req, resp);
        } else if ("all".equals(action)) {
            List<Session> list = sessionDAO.findAll();
            req.setAttribute("list", list);
            req.getRequestDispatcher("/session_admin.jsp").forward(req, resp);
        } else if ("add".equals(action)) {
            List<Script> scripts = scriptDAO.findAll();
            req.setAttribute("scripts", scripts);
            req.getRequestDispatcher("/session_add.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("add".equals(action)) {
            Session s = new Session();
            s.setScriptId(Integer.parseInt(req.getParameter("scriptId")));
            s.setSessionTime(Timestamp.valueOf(req.getParameter("sessionTime").replace("T", " ") + ":00"));
            s.setMaxPlayers(Integer.parseInt(req.getParameter("maxPlayers")));
            sessionDAO.add(s);
            resp.sendRedirect(req.getContextPath() + "/session?action=all");
        }
    }
}
