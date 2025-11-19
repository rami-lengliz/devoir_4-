package com.moetez.chanteurs.service;

import com.moetez.chanteurs.dto.HiphopDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
//@FeignClient(url = "http://localhost:7070", value = "HIPHOP")
//@FeignClient(name = "hiphop-microservice")
@FeignClient(value = "HIPHOP-MICROSERVICE",fallback = HiphopFallBack.class)
public interface APIClient {
    @GetMapping("/api/hiphops/{description}")
    HiphopDto getHiphopByDesc(@PathVariable("description")
                               String hiphopDescription
    );
}

