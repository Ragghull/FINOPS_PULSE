package com.dao;

import com.dto.AlertDto;
import com.dto.RecommendationDto;

import java.util.List;

public interface TeamOwnerDao {

    List<AlertDto> getMyAlerts(String username);

    List<RecommendationDto> getMyRecommendations(String username);

    boolean updateRecommendation(String username, long id, String status);
}
