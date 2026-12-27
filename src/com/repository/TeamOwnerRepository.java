package com.repository;

import com.dto.AlertDto;
import com.dto.RecommendationDto;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// All the SQL for the team owner menu is in this class
public class TeamOwnerRepository {

    // Option 1: alerts of the logged-in owner's team only
    public List<AlertDto> getMyAlerts(String username) {
        List<AlertDto> alerts = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """ 
                    SELECT t.team_name, a.message, a.alert_date
                    FROM alert a
                    JOIN team t ON a.team_id = t.id
                    JOIN user u ON t.user_id = u.id
                    WHERE u.username = ?
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);   // fills the ? in WHERE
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

    // Option 2: recommendations for the logged-in owner's resources only
    public List<RecommendationDto> getMyRecommendations(String username) {
        List<RecommendationDto> recommendations = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    SELECT rec.id, r.resource_name, t.team_name, rec.reason, rec.status
                    FROM recommendation rec
                    JOIN resource r ON rec.resource_id = r.id
                    JOIN team t ON r.team_id = t.id
                    JOIN user u ON t.user_id = u.id
                    WHERE u.username = ?
                    """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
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

    public boolean updateRecommendation(String username, long id, String status)
    {
        try (Connection con = DBConnection.dbConnect()) {
                String sql = """
                        UPDATE recommendation rec
                        JOIN resource r ON rec.resource_id = r.id
                        JOIN team t ON r.team_id = t.id
                        JOIN user u ON t.user_id = u.id
                        SET rec.status = ?
                        WHERE rec.id = ? AND u.username = ?
                        """;
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, status);
            ps.setLong(2,id);
            ps.setString(3, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            IO.println("Database problem: " + e.getMessage());
            return false;        }
    }
}
