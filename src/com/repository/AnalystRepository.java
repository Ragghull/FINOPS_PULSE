package com.repository;

import com.dto.AlertDto;
import com.dto.RecommendationDto;
import com.dto.ResourceDto;
import com.dto.TeamCostDto;
import com.model.Budget;
import com.model.CloudAccount;
import com.model.CostRecord;
import com.model.Resource;
import com.utility.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// All the SQL for the analyst menu is in this class
public class AnalystRepository {


    // Option 1: saves a new cloud account
    public boolean addCloudAccount(CloudAccount account) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "INSERT INTO cloud_account(provider, account_name) VALUES(?,?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, account.getProvider());
            ps.setString(2, account.getAccountName());
            return ps.executeUpdate() > 0;   // true if a row was saved

        } catch (SQLException e) {
            IO.println("Database problem: " + e.getMessage());
            return false;
        }
    }

    // Option 2: gives back all resources (LEFT JOIN keeps the untagged ones)
    public List<ResourceDto> getAllResources() {
        List<ResourceDto> resources = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    SELECT r.id, r.resource_name, r.resource_type, c.account_name,
                           COALESCE(t.team_name, 'UNTAGGED') AS team_name
                    FROM resource r
                    JOIN cloud_account c ON r.cloud_account_id = c.id
                    LEFT JOIN team t ON r.team_id = t.id
                    ORDER BY r.id
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();   // runs the SELECT, rs holds the rows

            while (rs.next()) {   // goes to the next row until none are left
                ResourceDto dto = new ResourceDto(   // one row becomes one object
                        rs.getInt("id"),
                        rs.getString("resource_name"),
                        rs.getString("resource_type"),
                        rs.getString("account_name"),
                        rs.getString("team_name"));
                resources.add(dto);
            }
        } catch (SQLException e) {
            IO.println("Database problem: " + e.getMessage());
        }

        return resources;
    }

    // Option 3: saves a new resource (team_id stays NULL, so it is untagged)
    public boolean addResources(Resource resource) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "INSERT INTO resource(resource_name, resource_type, cloud_account_id) VALUES(?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, resource.getResourceName());
            ps.setString(2, resource.getResourceType());
            ps.setLong(3, resource.getCloudAccount().getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            IO.println("Resource not added " + e.getMessage());
            return false;
        }
    }

    // Option 4: gives a resource to a team
    public boolean tagResources(long resource_id, long team_id) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "UPDATE resource SET team_id = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, team_id);   // first ? = the team
            ps.setLong(2, resource_id);   // second ? = the resource
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            IO.println("Resource not tagged " + e.getMessage());
            return false;
        }
    }

    // Option 5: saves one day's cost, then checks the team's budget
    public boolean addCostRecord(CostRecord record) {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = "insert into cost_record(resource_id, cost_date, amount, avg_utilisation) values(?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, record.getResource().getId());   // the resource's id, not the record's id
            ps.setDate(2, Date.valueOf(record.getCostDate()));   // Java date to SQL date
            ps.setDouble(3, record.getAmount());
            ps.setDouble(4, record.getAvgUtilisation());

            int rows = ps.executeUpdate();
            if (rows > 0) {   // check the budget only if the cost was saved
                CallableStatement cs = con.prepareCall("{CALL check_budget(?,?)}");
                cs.setLong(1, record.getResource().getId());
                cs.setDate(2, Date.valueOf(record.getCostDate()));
                cs.execute();   // saves an alert if the team crossed its threshold
            }
            return rows > 0;
        } catch (SQLException e) {
            IO.println("Cost Record not added " + e.getMessage());
            return false;
        }
    }

    // Option 6: total cost of each team (untagged costs are shown as UNALLOCATED)
    public List<TeamCostDto> getCostByTeam() {
        List<TeamCostDto> teamcost = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """ 
                                SELECT COALESCE(t.team_name, 'UNALLOCATED') AS team_name,
                                SUM(c.amount) AS total_cost
                                FROM cost_record c
                                JOIN resource r ON c.resource_id = r.id
                                LEFT JOIN team t ON r.team_id = t.id
                                GROUP BY t.team_name;
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                TeamCostDto dto = new TeamCostDto(
                        rs.getString("team_name"),
                        rs.getDouble("total_cost")
                );
                teamcost.add(dto);
            }
        } catch (SQLException e) {
            IO.println("Database problem: " + e.getMessage());
        }

        return teamcost;
    }

    // Option 7: saves a budget, or updates it if the team already has one
    public boolean setBudget(Budget budget) {

        try (Connection con = DBConnection.dbConnect()) {
            String sql = "INSERT INTO budget(team_id, monthly_limit, threshold_pct) VALUES(?,?,?) ON DUPLICATE KEY UPDATE monthly_limit = ?, threshold_pct = ?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, budget.getTeam().getId());   // 1 to 3: for a new budget
            ps.setDouble(2, budget.getMonthlyLimit());
            ps.setInt(3, budget.getThresholdPct());
            ps.setDouble(4, budget.getMonthlyLimit());   // 4 and 5: for updating an old budget
            ps.setInt(5, budget.getThresholdPct());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            IO.println("Database problem: " + e.getMessage());
            return false;
        }
    }

    // Option 8: gives back all alerts with their team name
    public List<AlertDto> getAllAlerts() {
        List<AlertDto> alerts = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """ 
                    SELECT t.team_name, a.message, a.alert_date
                    FROM alert a
                    JOIN team t ON a.team_id = t.id
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                AlertDto dto = new AlertDto(
                        rs.getString("team_name"),
                        rs.getString("message"),
                        rs.getDate("alert_date").toLocalDate()   // SQL date to Java date
                );
                alerts.add(dto);
            }
        } catch (SQLException e) {
            IO.println("Database problem: " + e.getMessage());
        }

        return alerts;
    }

    public int generateRecommendations() {
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """ 
                    INSERT INTO recommendation(resource_id, reason)
                    SELECT resource_id, CONCAT('Average utilisation is only ', AVG(avg_utilisation), '%')
                    FROM cost_record
                    GROUP BY resource_id
                    HAVING AVG(avg_utilisation) < 20
                    AND resource_id NOT IN (SELECT resource_id FROM recommendation);
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeUpdate();
        } catch (SQLException e) {
            IO.println("Database problem: " + e.getMessage());
            return 0;
        }

    }

    // Option 10: gives back all recommendations with their resource and team name
    public List<RecommendationDto> getAllRecommendations() {
        List<RecommendationDto> recommendations = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    SELECT rec.id, r.resource_name,
                           COALESCE(t.team_name, 'UNTAGGED') AS team_name,
                           rec.reason, rec.status
                    FROM recommendation rec
                    JOIN resource r ON rec.resource_id = r.id
                    LEFT JOIN team t ON r.team_id = t.id
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                RecommendationDto dto = new RecommendationDto(
                        rs.getInt("id"),
                        rs.getString("resource_name"),
                        rs.getString("team_name"),
                        rs.getString("reason"),
                        rs.getString("status")
                );
                recommendations.add(dto);
            }
        } catch (SQLException e) {
            IO.println("Database problem: " + e.getMessage());
        }

        return recommendations;
    }
}
