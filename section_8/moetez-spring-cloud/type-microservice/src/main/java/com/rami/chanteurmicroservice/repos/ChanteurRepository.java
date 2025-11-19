package com.rami.chanteurmicroservice.repos;
import com.rami.chanteurmicroservice.entities.Chanteur;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ChanteurRepository extends JpaRepository<Chanteur, Long> {
    Chanteur findByChanteurDescription(String chanteurDescription);


}

