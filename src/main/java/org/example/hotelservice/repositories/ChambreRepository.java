package org.example.hotelservice.repositories;

import org.example.hotelservice.entities.Chambre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface ChambreRepository extends JpaRepository<Chambre, Long> {
}
