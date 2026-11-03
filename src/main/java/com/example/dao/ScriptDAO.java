package com.example.dao;

import com.example.model.Script;
import com.example.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScriptDAO {

    public List<Script> findAll() {
        List<Script> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT * FROM script ORDER BY id DESC");
            rs = ps.executeQuery();
            while (rs.next()) {
                Script s = new Script();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setType(rs.getString("type"));
                s.setPlayerCount(rs.getInt("player_count"));
                s.setDifficulty(rs.getInt("difficulty"));
                s.setPrice(rs.getBigDecimal("price"));
                s.setDescription(rs.getString("description"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }

    public Script findById(int id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT * FROM script WHERE id=?");
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                Script s = new Script();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setType(rs.getString("type"));
                s.setPlayerCount(rs.getInt("player_count"));
                s.setDifficulty(rs.getInt("difficulty"));
                s.setPrice(rs.getBigDecimal("price"));
                s.setDescription(rs.getString("description"));
                return s;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return null;
    }

    public boolean add(Script s) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("INSERT INTO script(name,type,player_count,difficulty,price,description) VALUES(?,?,?,?,?,?)");
            ps.setString(1, s.getName());
            ps.setString(2, s.getType());
            ps.setInt(3, s.getPlayerCount());
            ps.setInt(4, s.getDifficulty());
            ps.setBigDecimal(5, s.getPrice());
            ps.setString(6, s.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps);
        }
        return false;
    }

    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("DELETE FROM script WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps);
        }
        return false;
    }
}
