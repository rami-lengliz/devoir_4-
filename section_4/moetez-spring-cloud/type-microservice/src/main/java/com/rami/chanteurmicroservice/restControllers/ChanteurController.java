package com.rami.chanteurmicroservice.restControllers;

import com.rami.chanteurmicroservice.dto.ChanteurDto;

import com.rami.chanteurmicroservice.entities.Chanteur;
import com.rami.chanteurmicroservice.repos.ChanteurRepository;
import com.rami.chanteurmicroservice.service.ChanteurService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/chanteurs")
@AllArgsConstructor

public class ChanteurController {
    private ChanteurService chanteurService;

    @GetMapping("/description/{description}")
    public ResponseEntity<ChanteurDto> getChanteur(@PathVariable("description") String description) {
        return new ResponseEntity<ChanteurDto>(
                chanteurService.getChanteurByDescription(description), HttpStatus.OK);

    }

    @Bean
    CommandLineRunner commandLineRunner(ChanteurRepository chanteurRepo) {
        return args -> {
            chanteurRepo.save(
                    Chanteur.builder().chanteurName("normal")
                            .chanteurDescription("les normal")
                            .build());
        };
    }

}
