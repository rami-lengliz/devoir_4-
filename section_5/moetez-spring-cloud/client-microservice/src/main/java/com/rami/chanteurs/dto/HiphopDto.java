package com.rami.chanteurs.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class HiphopDto {
    private Long id;
    @JsonProperty("chanteurName")
    private String hiphopName;
    @JsonProperty("chanteurDescription")
    private String hiphopDescription;
}


