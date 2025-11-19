package com.rami.chanteurs.repos;

import com.rami.chanteurs.entities.Chanteur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChanteurRepository extends JpaRepository<Chanteur, Long> {
}
