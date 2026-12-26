package com.repository;

import com.dto.ResourceDto;
import com.model.CloudAccount;
import com.model.CostRecord;
import com.model.Resource;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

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

    // no parameters: we want every resource. It gives back a list of ResourceDto
    public List<ResourceDto> getAllResources() {
        List<ResourceDto> resources = new ArrayList<>();       // empty list, filled row by row below

        try (Connection con = DBConnection.dbConnect()) {      // opens the connection, closes it by itself
            // JOIN: every resource has a cloud account
            // LEFT JOIN: keeps resources that have no team
            // COALESCE: shows 'UNTAGGED' when the team name is NULL
            String sql = """
                    SELECT r.id, r.resource_name, r.resource_type, c.account_name,
                           COALESCE(t.team_name, 'UNTAGGED') AS team_name
                    FROM resource r
                    JOIN cloud_account c ON r.cloud_account_id = c.id
                    LEFT JOIN team t ON r.team_id = t.id
                    ORDER BY r.id
                    """;

            PreparedStatement ps = con.prepareStatement(sql);  // prepares the SQL (no ? here, so nothing to set)
            ResultSet rs = ps.executeQuery();                  // runs the SELECT, rs holds the rows

            while (rs.next()) {                                // moves to the next row, false when no rows are left
                ResourceDto dto = new ResourceDto(             // one row becomes one object
                        rs.getInt("id"),                       // reads each column by its name,
                        rs.getString("resource_name"),         // in the same order as the record
                        rs.getString("resource_type"),
                        rs.getString("account_name"),
                        rs.getString("team_name"));
                resources.add(dto);                            // puts the object in the list
            }
        } catch (SQLException e) {                             // runs if the database has a problem
            IO.println("Database problem: " + e.getMessage());
        }

        return resources;                                      // gives the list to AnalystDaoImpl
    }

    public boolean addResources(Resource resource) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "INSERT INTO resource(resource_name, resource_type, cloud_account_id) VALUES(?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, resource.getResourceName());
            ps.setString(2, resource.getResourceType());
            ps.setLong(3, resource.getCloudAccount().getId());
            return ps.executeUpdate() > 0; // 1 means it worked

        } catch (SQLException e) {
            IO.println("Resource not added " + e.getMessage());
            return false;
        }
    }

    public boolean tagResources(long resource_id, long team_id) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "UPDATE resource SET team_id = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, team_id);      // first ?  → SET team_id
            ps.setLong(2, resource_id);      // second ? → WHERE id
            return ps.executeUpdate() > 0;       // same as in addResources
        } catch (SQLException e) {
            IO.println("Resource not tagged " + e.getMessage());
            return false;
        }
    }

    public boolean addCostRecord(CostRecord record)
    {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "insert into cost_record(resource_id, cost_date, amount, avg_utilisation) values(?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, record.getResource().getId());        // the RESOURCE's id, not the record's own id
            ps.setDate(2, Date.valueOf(record.getCostDate()));  // LocalDate (Java) to Date (SQL)
            ps.setDouble(3,record.getAmount());
            ps.setDouble(4,record.getAvgUtilisation());

            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            IO.println("Cost Record not added " + e.getMessage());
            return false;
        }
    }
}

