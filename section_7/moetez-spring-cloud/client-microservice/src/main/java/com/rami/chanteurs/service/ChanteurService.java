package com.rami.chanteurs.service;

import com.rami.chanteurs.dto.APIResponseDto;
import com.rami.chanteurs.dto.ChanteurDto;

public interface ChanteurService {
    APIResponseDto getChanteurById(Long id);
}

