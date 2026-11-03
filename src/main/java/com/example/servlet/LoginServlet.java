package com.example.servlet;

import com.example.model.User;
import com.example.dao.UserDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("login".equals(action)) {
            String username = req.getParameter("username");
            String password = req.getParameter("password");
            User user = userDAO.login(username, password);
            if (user != null) {
                HttpSession session = req.getSession();
                session.setAttribute("user", user);
                resp.sendRedirect(req.getContextPath() + "/index.jsp");
            } else {
                req.setAttribute("error", "用户名或密码错误");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
            }
        } else if ("register".equals(action)) {
            String username = req.getParameter("username");
            String password = req.getParameter("password");
            String nickname = req.getParameter("nickname");
            String phone = req.getParameter("phone");
            User u = new User();
            u.setUsername(username);
            u.setPassword(password);
            u.setNickname(nickname);
            u.setPhone(phone);
            boolean ok = userDAO.register(u);
            if (ok) {
                resp.sendRedirect(req.getContextPath() + "/login.jsp?reg=1");
            } else {
                req.setAttribute("error", "注册失败，用户名可能已存在");
                req.getRequestDispatcher("/register.jsp").forward(req, resp);
            }
        } else if ("logout".equals(action)) {
            req.getSession().invalidate();
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doPost(req, resp);
    }
}
