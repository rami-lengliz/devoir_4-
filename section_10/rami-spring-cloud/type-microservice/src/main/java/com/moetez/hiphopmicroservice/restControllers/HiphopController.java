package com.moetez.hiphopmicroservice.restControllers;
import com.moetez.hiphopmicroservice.config.Configuration;
import com.moetez.hiphopmicroservice.dto.HiphopDto;

import com.moetez.hiphopmicroservice.entities.Hiphop;
import com.moetez.hiphopmicroservice.repos.HiphopRepository;
import com.moetez.hiphopmicroservice.service.HiphopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
@RequestMapping("/api/hiphops")


public class HiphopController {
   /* @Autowired
    Configuration configuration;*/
    @Autowired
    private HiphopService hiphopService;

    /*@Value("${build.version}")
    private String buildVersion;*/
    @GetMapping("{description}")
    public ResponseEntity<HiphopDto> getHiphop(@PathVariable("description") String description) {
        return new ResponseEntity<HiphopDto>(
                hiphopService.getHiphopByDescription(description),HttpStatus.OK);

    }
   @Bean
    CommandLineRunner commandLineRunner(HiphopRepository hiphopRepo) {
        return args -> {
            hiphopRepo.save(
                    Hiphop.builder().hiphopName("normal")
                            .hiphopDescription("les normal")
                            .build()
            );
        };
    }
    /*@GetMapping("/version")
    public ResponseEntity<String> version()
    {
        return ResponseEntity.status(HttpStatus.OK).body(buildVersion);
    }
    @GetMapping("/author")
    public ResponseEntity<String> retrieveAuthorInfo() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(configuration.getName()+" "+configuration.getEmail() );
    }*/

}

