package com.moetez.hiphopmicroservice.repos;
import com.moetez.hiphopmicroservice.entities.Hiphop;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HiphopRepository extends JpaRepository<Hiphop, Long> {
    Hiphop findByHiphopDescription(String hiphopDescription);


}

