package com.example.servlet;

import com.example.model.Reservation;
import com.example.model.Session;
import com.example.model.User;
import com.example.dao.ReservationDAO;
import com.example.dao.SessionDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/reservation")
public class ReservationServlet extends HttpServlet {
    private ReservationDAO reservationDAO = new ReservationDAO();
    private SessionDAO sessionDAO = new SessionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String action = req.getParameter("action");

        if ("my".equals(action) || action == null) {
            List<Reservation> list = reservationDAO.findByUserId(user.getId());
            req.setAttribute("list", list);
            req.getRequestDispatcher("/my_reservation.jsp").forward(req, resp);
        } else if ("add".equals(action)) {
            int sessionId;
            int playerCount;
            try {
                sessionId = Integer.parseInt(req.getParameter("sessionId"));
                playerCount = Integer.parseInt(req.getParameter("playerCount"));
            } catch (NumberFormatException e) {
                req.setAttribute("error", "参数格式不正确，请从场次列表重新选择");
                req.setAttribute("list", sessionDAO.findAvailable());
                req.getRequestDispatcher("/session_list.jsp").forward(req, resp);
                return;
            }

            // 业务校验 1：单次预约人数必须为 1~4 人
            if (playerCount < 1 || playerCount > 4) {
                req.setAttribute("error", "单次预约人数需在 1~4 人之间");
                req.setAttribute("list", sessionDAO.findAvailable());
                req.getRequestDispatcher("/session_list.jsp").forward(req, resp);
                return;
            }

            // 业务校验 2：同一用户在同一场次只能有一条有效预约，防止刷新/重复点击造成重复占位
            if (reservationDAO.countActive(user.getId(), sessionId) > 0) {
                req.setAttribute("error", "你已经预约过该场次，请勿重复提交");
                req.setAttribute("list", sessionDAO.findAvailable());
                req.getRequestDispatcher("/session_list.jsp").forward(req, resp);
                return;
            }

            Session s = sessionDAO.findById(sessionId);
            if (s == null || s.getStatus() != 1) {
                req.setAttribute("error", "该场次不可预约");
                List<Session> list = sessionDAO.findAvailable();
                req.setAttribute("list", list);
                req.getRequestDispatcher("/session_list.jsp").forward(req, resp);
                return;
            }
            if (s.getBookedCount() + playerCount > s.getMaxPlayers()) {
                req.setAttribute("error", "剩余位置不足，仅剩" + (s.getMaxPlayers() - s.getBookedCount()) + "个位置");
                List<Session> list = sessionDAO.findAvailable();
                req.setAttribute("list", list);
                req.getRequestDispatcher("/session_list.jsp").forward(req, resp);
                return;
            }

            Reservation r = new Reservation();
            r.setUserId(user.getId());
            r.setSessionId(sessionId);
            r.setPlayerCount(playerCount);
            boolean ok = reservationDAO.add(r);
            if (ok) {
                sessionDAO.updateBookedCount(sessionId, playerCount);
            }
            resp.sendRedirect(req.getContextPath() + "/reservation?action=my");
        } else if ("cancel".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            Reservation r = reservationDAO.findById(id);
            if (r != null && r.getStatus() == 1) {
                reservationDAO.cancel(id, user.getId());
                sessionDAO.updateBookedCount(r.getSessionId(), -r.getPlayerCount());
            }
            resp.sendRedirect(req.getContextPath() + "/reservation?action=my");
        } else if ("all".equals(action)) {
            // 加固：管理端列表只允许 role=1（管理员），普通用户直接拼 URL 也会被挡回“我的预约”
            User current = (User) req.getSession().getAttribute("user");
            if (current == null || current.getRole() != 1) {
                resp.sendRedirect(req.getContextPath() + "/reservation?action=my");
                return;
            }
            List<Reservation> list = reservationDAO.findAll();
            req.setAttribute("list", list);
            req.getRequestDispatcher("/reservation_admin.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
