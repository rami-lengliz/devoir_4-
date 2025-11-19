package com.rami.chanteurs.service;

import com.rami.chanteurs.dto.APIResponseDto;
import com.rami.chanteurs.dto.ChanteurDto;
import com.rami.chanteurs.dto.HiphopDto;
import com.rami.chanteurs.entities.Chanteur;
import com.rami.chanteurs.repos.ChanteurRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@AllArgsConstructor
@Service
public class ChanteurServiceImlp implements ChanteurService {
    @Autowired
    private ChanteurRepository chanteurRepository;
     //private WebClient webClient;
     private APIClient apiClient;

    @Override
    public APIResponseDto getChanteurById(Long id){
        Chanteur chanteur = chanteurRepository.findById(id).get();

        HiphopDto hiphopDto = apiClient.getHiphopByDesc(chanteur.getChanteurDesc());
                /*.uri("http://localhost:7070/api/chanteurs/" + chanteur.getChanteurDesc())
                        .retrieve()
                        .bodyToMono(HiphopDto.class)
                        .block();*/
                ChanteurDto chanteurDto = new ChanteurDto(
                        chanteur.getId(),
                        chanteur.getName(),
                        chanteur.getAdresse(),
                        chanteur.getChanteurDesc(),
                        hiphopDto.getHiphopName() != null ? hiphopDto.getHiphopName() : "");
        APIResponseDto apiResponseDto = new APIResponseDto();
        apiResponseDto.setChanteurDto(chanteurDto);
        apiResponseDto.setHiphopDto(hiphopDto);
        return  apiResponseDto;


    }

}

