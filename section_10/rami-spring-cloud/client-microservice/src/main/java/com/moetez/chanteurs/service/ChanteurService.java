package com.moetez.chanteurs.service;

import com.moetez.chanteurs.dto.APIResponseDto;
import com.moetez.chanteurs.dto.ChanteurDto;

public interface ChanteurService {
    APIResponseDto getChanteurById(Long id);
}

