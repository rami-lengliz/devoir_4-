package com.moetez.chanteurs.restControllers;

import com.moetez.chanteurs.config.Configuration;
import com.moetez.chanteurs.dto.APIResponseDto;
import com.moetez.chanteurs.dto.ChanteurDto;
import com.moetez.chanteurs.entities.Chanteur;
import com.moetez.chanteurs.repos.ChanteurRepository;
import com.moetez.chanteurs.service.ChanteurService;
import org.springframework.beans.factory.annotation.Autowired;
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
    @Autowired
    Configuration configuration;

    @GetMapping("{id}")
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
                            .HiphopDesc("les normal")
                            .build());
        };
    }
    @GetMapping("/author")
    public ResponseEntity<String> retrieveAuthorInfo() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(configuration.getName()+" "+configuration.getEmail() );
    }
}

