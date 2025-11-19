package com.rami.chanteurmicroservice.service;

import com.rami.chanteurmicroservice.dto.ChanteurDto;
import com.rami.chanteurmicroservice.entities.Chanteur;
import com.rami.chanteurmicroservice.repos.ChanteurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChanteurServiceImpl implements ChanteurService{

    @Autowired
    ChanteurRepository ChanteurRepo;

    @Override
    public ChanteurDto getChanteurByDescription(String description) {
        Chanteur chanteur = ChanteurRepo.findByChanteurDescription(description);
        if (chanteur == null) {
            throw new RuntimeException("Chanteur not found with description: " + description);
        }
        ChanteurDto dto = new ChanteurDto(
                chanteur.getId(),
                chanteur.getChanteurName(),
                chanteur.getChanteurDescription()

        );
        return dto;
    }
}

