package com.rami.chanteurs.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class ChanteurDto {
    private Long id;
    private String Name;
    private String Adresse;
    private String ChanteurDesc;
    private String ChanteurName;
}

