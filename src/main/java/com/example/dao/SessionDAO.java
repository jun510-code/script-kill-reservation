package com.example.dao;

import com.example.model.Session;
import com.example.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SessionDAO {

    public List<Session> findAll() {
        List<Session> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, sc.name AS script_name FROM session s LEFT JOIN script sc ON s.script_id=sc.id ORDER BY s.session_time ASC";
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

    public List<Session> findAvailable() {
        List<Session> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, sc.name AS script_name FROM session s LEFT JOIN script sc ON s.script_id=sc.id WHERE s.status=1 AND s.session_time > NOW() ORDER BY s.session_time ASC";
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

    public Session findById(int id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, sc.name AS script_name FROM session s LEFT JOIN script sc ON s.script_id=sc.id WHERE s.id=?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return null;
    }

    public boolean add(Session s) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("INSERT INTO session(script_id,session_time,max_players) VALUES(?,?,?)");
            ps.setInt(1, s.getScriptId());
            ps.setTimestamp(2, s.getSessionTime());
            ps.setInt(3, s.getMaxPlayers());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps);
        }
        return false;
    }

    public boolean updateBookedCount(int sessionId, int delta) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("UPDATE session SET booked_count = booked_count + ?, status = IF(booked_count + ? >= max_players, 2, 1) WHERE id=?");
            ps.setInt(1, delta);
            ps.setInt(2, delta);
            ps.setInt(3, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps);
        }
        return false;
    }

    private Session mapRow(ResultSet rs) throws SQLException {
        Session s = new Session();
        s.setId(rs.getInt("id"));
        s.setScriptId(rs.getInt("script_id"));
        s.setScriptName(rs.getString("script_name"));
        s.setSessionTime(rs.getTimestamp("session_time"));
        s.setMaxPlayers(rs.getInt("max_players"));
        s.setBookedCount(rs.getInt("booked_count"));
        s.setStatus(rs.getInt("status"));
        return s;
    }
}
