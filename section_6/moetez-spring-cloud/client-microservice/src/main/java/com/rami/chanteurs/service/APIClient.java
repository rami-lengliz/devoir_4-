package com.rami.chanteurs.service;

import com.rami.chanteurs.dto.HiphopDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

//@FeignClient(url = "http://localhost:7070", value = "CHANTEUR")
@FeignClient(name = "CHANTEUR-MICROSERVICE")
public interface APIClient {
    @GetMapping("/api/chanteurs/description/{description}")
    HiphopDto getHiphopByDesc(@PathVariable("description") String description);
}

