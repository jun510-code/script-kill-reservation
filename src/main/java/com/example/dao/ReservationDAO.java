package com.example.dao;

import com.example.model.Reservation;
import com.example.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    public List<Reservation> findByUserId(int userId) {
        List<Reservation> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT r.*, u.username, sc.name AS script_name, s.session_time " +
                    "FROM reservation r " +
                    "LEFT JOIN user u ON r.user_id=u.id " +
                    "LEFT JOIN session s ON r.session_id=s.id " +
                    "LEFT JOIN script sc ON s.script_id=sc.id " +
                    "WHERE r.user_id=? ORDER BY r.create_time DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }

    public List<Reservation> findAll() {
        List<Reservation> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT r.*, u.username, sc.name AS script_name, s.session_time FROM reservation r " +
                    "LEFT JOIN user u ON r.user_id=u.id " +
                    "LEFT JOIN session s ON r.session_id=s.id " +
                    "LEFT JOIN script sc ON s.script_id=sc.id " +
                    "ORDER BY r.create_time DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }

    public boolean add(Reservation r) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("INSERT INTO reservation(user_id,session_id,player_count) VALUES(?,?,?)");
            ps.setInt(1, r.getUserId());
            ps.setInt(2, r.getSessionId());
            ps.setInt(3, r.getPlayerCount());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps);
        }
        return false;
    }

    public boolean cancel(int id, int userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("UPDATE reservation SET status=2 WHERE id=? AND user_id=? AND status=1");
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps);
        }
        return false;
    }

    public Reservation findById(int id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT * FROM reservation WHERE id=?");
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                Reservation r = new Reservation();
                r.setId(rs.getInt("id"));
                r.setUserId(rs.getInt("user_id"));
                r.setSessionId(rs.getInt("session_id"));
                r.setPlayerCount(rs.getInt("player_count"));
                r.setStatus(rs.getInt("status"));
                r.setCreateTime(rs.getTimestamp("create_time"));
                return r;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return null;
    }

    /** 统计某用户在某场次上仍然有效的预约条数，用于阻止重复提交 */
    public int countActive(int userId, int sessionId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT COUNT(*) FROM reservation WHERE user_id=? AND session_id=? AND status=1");
            ps.setInt(1, userId);
            ps.setInt(2, sessionId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return 0;
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setUsername(rs.getString("username"));
        r.setSessionId(rs.getInt("session_id"));
        r.setScriptName(rs.getString("script_name"));
        r.setSessionTime(rs.getTimestamp("session_time"));
        r.setPlayerCount(rs.getInt("player_count"));
        r.setStatus(rs.getInt("status"));
        r.setCreateTime(rs.getTimestamp("create_time"));
        return r;
    }
}
