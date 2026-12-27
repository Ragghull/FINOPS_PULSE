package com.dto;

import java.time.LocalDate;
import java.util.Date;

public record AlertDto(
        String team_name,
        String message,
        LocalDate alertDate
) {
}
