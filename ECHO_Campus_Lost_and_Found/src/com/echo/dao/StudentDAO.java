package com.echo.dao;

import com.echo.config.DBConnection;
import com.echo.model.Student;
import com.echo.util.PasswordUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    public void register(String name, String email, String password) throws SQLException {
        if (name == null || email == null || password == null
                || name.isBlank() || email.isBlank() || password.length() < 8)
            throw new IllegalArgumentException("Name/email are required; password must be at least 8 characters.");
        if (name.length() > 100 || email.length() > 150
                || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
            throw new IllegalArgumentException("Enter a valid email and keep name/email within database limits.");
        String sql = "INSERT INTO students(name,email,password_hash) VALUES(?,?,?)";
        try (Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,name); p.setString(2,email); p.setString(3,PasswordUtil.hash(password)); p.executeUpdate();
        }
    }

    public Student login(String email, String password) throws SQLException {
        String sql = "SELECT id,name,email FROM students WHERE email=? AND password_hash=?";
        try (Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,email); p.setString(2,PasswordUtil.hash(password));
            try (ResultSet r=p.executeQuery()) {
                return r.next() ? new Student(r.getInt("id"),r.getString("name"),r.getString("email")) : null;
            }
        }
    }

    public List<Student> findAll() throws SQLException {
        List<Student> list=new ArrayList<>();
        try (Connection c=DBConnection.getConnection();
             PreparedStatement p=c.prepareStatement("SELECT id,name,email FROM students ORDER BY id");
             ResultSet r=p.executeQuery()) {
            while(r.next()) list.add(new Student(r.getInt(1),r.getString(2),r.getString(3)));
        }
        return list;
    }
}
