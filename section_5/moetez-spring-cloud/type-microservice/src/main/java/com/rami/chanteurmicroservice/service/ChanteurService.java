package com.rami.chanteurmicroservice.service;

import com.rami.chanteurmicroservice.dto.ChanteurDto;
import org.springframework.stereotype.Service;


public interface ChanteurService {
    ChanteurDto getChanteurByDescription(String description );

}

