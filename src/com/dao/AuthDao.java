package com.dao;

import com.enums.Role;
import com.model.Team;

public interface AuthDao {

    Role login(String username, String password);
    void signUp(Team team);
}
