package com.rami.chanteurs.restControllers;

import com.rami.chanteurs.dto.APIResponseDto;
import com.rami.chanteurs.dto.ChanteurDto;
import com.rami.chanteurs.entities.Chanteur;
import com.rami.chanteurs.repos.ChanteurRepository;
import com.rami.chanteurs.service.ChanteurService;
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

    @GetMapping("/id/{id}")
    public ResponseEntity<APIResponseDto> getChanteurById(@PathVariable("id") Long id) {
        return new ResponseEntity<APIResponseDto>(chanteurService.getChanteurById(id), HttpStatus.OK);
    }

    @Bean
    CommandLineRunner commandLineRunner(ChanteurRepository chanteurRepository) {
        return args -> {
            chanteurRepository.save(
                    Chanteur.builder()
                            .Name("rami lengliz")
                            .Adresse("tunis")
                            .ChanteurDesc("les normal")
                            .build());
        };
    }
}

