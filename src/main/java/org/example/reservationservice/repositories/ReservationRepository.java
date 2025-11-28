package org.example.reservationservice.repositories;

import org.example.reservationservice.entities.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // vrai si une autre réservation chevauche la période donnée pour la même chambre
    boolean existsByChambreIdAndDateFinAfterAndDateDebutBefore(
            Long chambreId,
            LocalDate dateDebut,
            LocalDate dateFin
    );
}
