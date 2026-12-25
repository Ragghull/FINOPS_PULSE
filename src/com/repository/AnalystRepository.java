package com.repository;

import com.model.CloudAccount;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AnalystRepository {


    public boolean addCloudAccount(CloudAccount account) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "INSERT INTO cloud_account(provider, account_name) VALUES(?,?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, account.getProvider());
            ps.setString(2, account.getAccountName());
            return ps.executeUpdate() > 0; // 1 means it worked

        } catch (SQLException e) {
            IO.println("Database problem: " + e.getMessage());
            return false;
        }
    }
}
