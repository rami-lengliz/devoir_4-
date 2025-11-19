package com.rami.chanteurmicroservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChanteurDto {
    private Long id;
    private String chanteurName;
    private String chanteurDescription;
}

