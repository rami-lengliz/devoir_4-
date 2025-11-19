package com.moetez.chanteurs.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor

public class APIResponseDto {
    private ChanteurDto chanteurDto;
    private HiphopDto hiphopDto;
}

