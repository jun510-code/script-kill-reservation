package com.example.dao;

import com.example.model.Review;
import com.example.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    public List<Review> findByScriptId(int scriptId) {
        List<Review> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT r.*, u.nickname AS username FROM review r LEFT JOIN user u ON r.user_id=u.id WHERE r.script_id=? ORDER BY r.create_time DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, scriptId);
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

    public List<Review> findAll() {
        List<Review> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT r.*, u.nickname AS username, sc.name AS script_name FROM review r " +
                    "LEFT JOIN user u ON r.user_id=u.id " +
                    "LEFT JOIN script sc ON r.script_id=sc.id " +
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

    public boolean add(Review r) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("INSERT INTO review(user_id,script_id,score,content) VALUES(?,?,?,?)");
            ps.setInt(1, r.getUserId());
            ps.setInt(2, r.getScriptId());
            ps.setInt(3, r.getScore());
            ps.setString(4, r.getContent());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps);
        }
        return false;
    }

    private Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setUsername(rs.getString("username"));
        r.setScriptId(rs.getInt("script_id"));
        r.setScriptName(rs.getString("script_name"));
        r.setScore(rs.getInt("score"));
        r.setContent(rs.getString("content"));
        r.setCreateTime(rs.getTimestamp("create_time"));
        return r;
    }
}
