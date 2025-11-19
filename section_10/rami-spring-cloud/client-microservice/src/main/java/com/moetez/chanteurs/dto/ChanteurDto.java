package com.moetez.chanteurs.dto;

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
    private String HiphopDesc;
    private String HiphopName;
}

