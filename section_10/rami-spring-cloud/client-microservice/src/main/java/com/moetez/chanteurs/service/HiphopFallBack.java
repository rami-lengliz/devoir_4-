package com.moetez.chanteurs.service;

import com.moetez.chanteurs.dto.HiphopDto;
import org.springframework.stereotype.Component;
@Component
public class HiphopFallBack implements APIClient {
    @Override
    public HiphopDto getHiphopByDesc(String hiphopDesc) {
        return null;
    }
}

