package com.echo.dao;

import com.echo.config.DBConnection;
import com.echo.util.PasswordUtil;
import java.sql.*;

public class AdminDAO {
    public boolean login(String username, String password) throws SQLException {
        String sql="SELECT id FROM admins WHERE username=? AND password_hash=?";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,username); p.setString(2,PasswordUtil.hash(password));
            try(ResultSet r=p.executeQuery()){ return r.next(); }
        }
    }
}
