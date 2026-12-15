package com.echo.dao;

import com.echo.config.DBConnection;
import com.echo.model.Claim;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClaimDAO {
    public void submit(int itemId, int studentId, String reason) throws SQLException {
        if (reason == null || reason.isBlank())
            throw new IllegalArgumentException("Claim reason is required.");
        if (reason.length() > 500)
            throw new IllegalArgumentException("Claim reason must be 500 characters or fewer.");
        String insert="INSERT INTO claims(item_id,claimant_id,reason) VALUES(?,?,?)";
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement check=c.prepareStatement("SELECT id,student_id FROM items WHERE id=? AND report_type='FOUND' AND status='OPEN' FOR UPDATE")) {
                    check.setInt(1,itemId);
                    try(ResultSet r=check.executeQuery()) {
                        if (!r.next()) throw new SQLException("Found item is not available for claiming.");
                        if (r.getInt("student_id") == studentId)
                            throw new SQLException("You cannot claim an item reported by your own account.");
                    }
                }
                try(PreparedStatement p=c.prepareStatement(insert)) {
                    p.setInt(1,itemId); p.setInt(2,studentId); p.setString(3,reason); p.executeUpdate();
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE items SET status='CLAIM_PENDING' WHERE id=?")) {
                    p.setInt(1,itemId); p.executeUpdate();
                }
                c.commit();
            } catch(Exception e) { c.rollback(); if(e instanceof SQLException) throw (SQLException)e; throw new SQLException(e); }
        }
    }

    public List<Claim> findByStudent(int studentId) throws SQLException {
        return query("SELECT id,item_id,claimant_id,reason,status FROM claims WHERE claimant_id=? ORDER BY created_at DESC", studentId);
    }
    public List<Claim> findPending() throws SQLException {
        return query("SELECT id,item_id,claimant_id,reason,status FROM claims WHERE status='PENDING' ORDER BY created_at", null);
    }
    private List<Claim> query(String sql, Integer studentId) throws SQLException {
        List<Claim> list=new ArrayList<>();
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            if(studentId!=null) p.setInt(1,studentId);
            try(ResultSet r=p.executeQuery()) {
                while(r.next()) list.add(new Claim(r.getInt("id"),r.getInt("item_id"),r.getInt("claimant_id"),r.getString("reason"),r.getString("status")));
            }
        }
        return list;
    }

    public void review(int claimId, boolean approve) throws SQLException {
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int itemId;
                try(PreparedStatement p=c.prepareStatement("SELECT item_id FROM claims WHERE id=? AND status='PENDING' FOR UPDATE")) {
                    p.setInt(1,claimId);
                    try(ResultSet r=p.executeQuery()) { if(!r.next()) throw new SQLException("Pending claim not found."); itemId=r.getInt(1); }
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE claims SET status=?, reviewed_at=CURRENT_TIMESTAMP WHERE id=?")) {
                    p.setString(1,approve?"APPROVED":"REJECTED"); p.setInt(2,claimId); p.executeUpdate();
                }
                String itemStatus = approve ? "RESOLVED" : "OPEN";
                try(PreparedStatement p=c.prepareStatement("UPDATE items SET status=? WHERE id=?")) {
                    p.setString(1,itemStatus); p.setInt(2,itemId); p.executeUpdate();
                }
                c.commit();
            } catch(Exception e) { c.rollback(); if(e instanceof SQLException) throw (SQLException)e; throw new SQLException(e); }
        }
    }
}
