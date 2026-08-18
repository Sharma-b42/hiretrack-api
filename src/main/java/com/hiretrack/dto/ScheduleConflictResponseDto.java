package com.hiretrack.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleConflictResponseDto {
    private boolean hasConflict;
    private String message;
    private String conflictingRound;
    private String conflictingCompany;
    private LocalDateTime conflictingStartTime;
    private LocalDateTime conflictingEndTime;
}
