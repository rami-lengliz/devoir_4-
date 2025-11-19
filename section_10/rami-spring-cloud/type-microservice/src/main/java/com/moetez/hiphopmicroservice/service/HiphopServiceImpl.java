package com.moetez.hiphopmicroservice.service;

import com.moetez.hiphopmicroservice.dto.HiphopDto;
import com.moetez.hiphopmicroservice.entities.Hiphop;
import com.moetez.hiphopmicroservice.repos.HiphopRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HiphopServiceImpl implements HiphopService{

    @Autowired
    HiphopRepository HiphopRepo;

    @Override
    public HiphopDto getHiphopByDescription(String description) {
        Hiphop hiphop = HiphopRepo.findByHiphopDescription(description);
        if (hiphop == null) {
            throw new RuntimeException("Hiphop not found with description: " + description);
        }
        HiphopDto dto = new HiphopDto(
                hiphop.getId(),
                hiphop.getHiphopName(),
                hiphop.getHiphopDescription()

        );
        return dto;
    }
}

