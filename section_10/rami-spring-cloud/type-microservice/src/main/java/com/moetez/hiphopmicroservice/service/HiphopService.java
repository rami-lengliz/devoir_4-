package com.moetez.hiphopmicroservice.service;

import com.moetez.hiphopmicroservice.dto.HiphopDto;
import org.springframework.stereotype.Service;


public interface HiphopService {
    HiphopDto getHiphopByDescription(String description );

}

