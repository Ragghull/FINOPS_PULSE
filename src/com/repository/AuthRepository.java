package com.repository;

import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.utility.DBConnection;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import com.exception.SignUpException;
import com.model.Team;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class AuthRepository {

    public Role login(String username, String password) {
        try (Connection con = DBConnection.dbConnect()) {     // 1. dial MySQL
            String sql = "{CALL login(?,?,?)}";               // 2. what to ask, 3 blanks
            CallableStatement cs = con.prepareCall(sql);      // 3. prepare the question
            cs.setString(1, username);                        // 4. fill blank 1
            cs.setString(2, password);                        // 5. fill blank 2
            cs.registerOutParameter(3, Types.VARCHAR);        // 6. blank 3 is for the answer
            cs.execute();                                     // 7. ask
            String role = cs.getString(3);                    // 8. hear the answer: "ANALYST"
            return Role.valueOf(role);                        // 9. text → Role.ANALYST
        } catch (SQLException e) {                            // 10. MySQL said no
            throw new InvalidCredentialsException("Invalid credentials");
        }                                                     // the connection closes by itself
    }


    public void signUp(Team team) {
        try (Connection con = DBConnection.dbConnect()) {
            con.setAutoCommit(false);                        // don't save anything yet
            try {
                // INSERT 1: user
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO user(username, password, role) VALUES (?,?,?)",
                        Statement.RETURN_GENERATED_KEYS);    // give me the new id
                ps.setString(1, team.getUser().getUsername());
                ps.setString(2, team.getUser().getPassword());
                ps.setString(3, team.getUser().getRole().name()); // enum to text
                ps.executeUpdate();                          // run the insert
                ResultSet rs = ps.getGeneratedKeys();        // get the new id
                rs.next();                                   // move to the first row
                long userId = rs.getLong(1);                 // read the id

                // INSERT 2: contact
                ps = con.prepareStatement(
                        "INSERT INTO contact(primary_contact, main_email) VALUES (?,?)",
                        Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, team.getContact().getPrimaryContact());
                ps.setString(2, team.getContact().getMainEmail());
                ps.executeUpdate();
                rs = ps.getGeneratedKeys();
                rs.next();
                long contactId = rs.getLong(1);

                // INSERT 3: team, using both ids
                ps = con.prepareStatement(
                        "INSERT INTO team(team_name, user_id, contact_id) VALUES (?,?,?)");
                ps.setString(1, team.getTeamName());
                ps.setLong(2, userId);
                ps.setLong(3, contactId);
                ps.executeUpdate();

                con.commit();                                // all 3 worked: save
            } catch (SQLException e) {
                con.rollback();                              // one failed: undo all
                throw e;                                     // pass it to the outer catch
            }
        } catch (SQLException e) {
            throw new SignUpException("Sign up failed: " + e.getMessage());
        }
    }
}
