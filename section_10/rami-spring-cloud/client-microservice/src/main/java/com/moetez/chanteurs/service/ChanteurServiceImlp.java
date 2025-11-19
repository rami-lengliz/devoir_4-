package com.moetez.chanteurs.service;
import com.moetez.chanteurs.dto.APIResponseDto;
import com.moetez.chanteurs.dto.ChanteurDto;
import com.moetez.chanteurs.dto.HiphopDto;
import com.moetez.chanteurs.entities.Chanteur;
import com.moetez.chanteurs.repos.ChanteurRepository;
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

        HiphopDto hiphopDto = apiClient.getHiphopByDesc(chanteur.getHiphopDesc());
        String hname;
                /*.uri("http://localhost:7070/api/hiphops/" + chanteur.getHiphopDesc())
                        .retrieve()
                        .bodyToMono(HiphopDto.class)
                        .block();*/

        if(hiphopDto == null)
        {
            hname  = "NOT AVAILABLE";
        }
        else
        {hname = hiphopDto.getHiphopName();   }
        ChanteurDto chanteurDto = new ChanteurDto(
                        chanteur.getId(),
                        chanteur.getName(),
                        chanteur.getAdresse(),
                        chanteur.getHiphopDesc(),
                        hname);
        APIResponseDto apiResponseDto = new APIResponseDto();
        apiResponseDto.setChanteurDto(chanteurDto);
        apiResponseDto.setHiphopDto(hiphopDto);
        return  apiResponseDto;


    }

}

