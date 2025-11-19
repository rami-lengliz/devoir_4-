package com.rami.chanteurs.service;

import com.rami.chanteurs.dto.APIResponseDto;

public interface ChanteurService {
    APIResponseDto getChanteurById(Long id);
}

