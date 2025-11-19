package com.moetez.chanteurs.repos;
import com.moetez.chanteurs.entities.Chanteur;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ChanteurRepository extends JpaRepository<Chanteur, Long>  {
}

