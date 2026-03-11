package com.kood.match_me.bio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BioDto {
    private UUID id;
    private UUID userId;
    private String dataType;
    private String dataValue;
    private Integer preferenceWeight;
    private LocalDateTime createdAt;
}