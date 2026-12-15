package com.echo.dao;

import com.echo.config.DBConnection;
import com.echo.model.Item;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {
    public void create(int studentId, String name, String description, String category, String location, String type) throws SQLException {
        if (name == null || category == null || location == null || type == null
                || name.isBlank() || category.isBlank() || location.isBlank())
            throw new IllegalArgumentException("Item name, category and location are required.");
        if (name.length() > 120 || category.length() > 60 || location.length() > 120
                || (description != null && description.length() > 500))
            throw new IllegalArgumentException("One or more item details exceed the allowed length.");
        if (!type.equals("LOST") && !type.equals("FOUND"))
            throw new IllegalArgumentException("Report type must be LOST or FOUND.");
        String sql="INSERT INTO items(student_id,item_name,description,category,location,report_type) VALUES(?,?,?,?,?,?)";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setInt(1,studentId); p.setString(2,name); p.setString(3,description); p.setString(4,category); p.setString(5,location); p.setString(6,type);
            p.executeUpdate();
        }
    }

    public List<Item> searchOpen(String keyword) throws SQLException {
        String sql="SELECT id,item_name,report_type,category,location,status FROM items WHERE status='OPEN' AND " +
            "(item_name LIKE ? OR description LIKE ? OR category LIKE ? OR location LIKE ?) ORDER BY created_at DESC";
        String k="%" + keyword + "%";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            for(int i=1;i<=4;i++) p.setString(i,k);
            return read(p);
        }
    }

    public List<Item> findByStudent(int studentId) throws SQLException {
        try(Connection c=DBConnection.getConnection();
            PreparedStatement p=c.prepareStatement("SELECT id,item_name,report_type,category,location,status FROM items WHERE student_id=? ORDER BY created_at DESC")) {
            p.setInt(1,studentId); return read(p);
        }
    }

    public List<Item> findAll() throws SQLException {
        try(Connection c=DBConnection.getConnection();
            PreparedStatement p=c.prepareStatement("SELECT id,item_name,report_type,category,location,status FROM items ORDER BY created_at DESC")) {
            return read(p);
        }
    }

    private List<Item> read(PreparedStatement p) throws SQLException {
        List<Item> list=new ArrayList<>();
        try(ResultSet r=p.executeQuery()) {
            while(r.next()) list.add(new Item(r.getInt("id"),r.getString("item_name"),r.getString("report_type"),
                r.getString("category"),r.getString("location"),r.getString("status")));
        }
        return list;
    }
}
