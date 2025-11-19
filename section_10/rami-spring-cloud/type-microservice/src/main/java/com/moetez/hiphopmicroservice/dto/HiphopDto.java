package com.moetez.hiphopmicroservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HiphopDto {
    private Long id;
    private String hiphopName;
    private String hiphopDescription;
}

