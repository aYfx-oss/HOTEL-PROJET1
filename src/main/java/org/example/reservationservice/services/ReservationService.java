package org.example.reservationservice.services;

import org.example.reservationservice.client.ChambreDto;
import org.example.reservationservice.client.HotelFeignClient;
import org.example.reservationservice.entities.Client;
import org.example.reservationservice.entities.Reservation;
import org.example.reservationservice.repositories.ClientRepository;
import org.example.reservationservice.repositories.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ClientRepository clientRepository;
    private final HotelFeignClient hotelFeignClient;

    public ReservationService(ReservationRepository reservationRepository,
                              ClientRepository clientRepository,
                              HotelFeignClient hotelFeignClient) {
        this.reservationRepository = reservationRepository;
        this.clientRepository = clientRepository;
        this.hotelFeignClient = hotelFeignClient;
    }

    public Reservation createReservation(Long clientId,
                                         Long hotelId,
                                         Long chambreId,
                                         LocalDate debut,
                                         LocalDate fin) {

        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new IllegalArgumentException("Dates de réservation invalides.");
        }

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable"));

        // Récupérer la chambre depuis hotel-service
        ChambreDto chambre = hotelFeignClient.getChambre(chambreId);
        if (chambre == null) {
            throw new IllegalArgumentException("Chambre introuvable");
        }

        // Vérifier disponibilité
        if (!checkAvailability(hotelId, chambreId, debut, fin)) {
            throw new IllegalStateException("La chambre n'est pas disponible pour ces dates.");
        }

        long nbNuits = ChronoUnit.DAYS.between(debut, fin);
        double montant = nbNuits * chambre.getPrix();

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setHotelId(hotelId);
        reservation.setChambreId(chambreId);
        reservation.setDateDebut(debut);
        reservation.setDateFin(fin);
        reservation.setMontant(montant);
        reservation.setStatut("CONFIRMEE");

        return reservationRepository.save(reservation);
    }

    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Réservation introuvable"));

        reservation.setStatut("ANNULEE");
        reservationRepository.save(reservation);
    }

    public boolean checkAvailability(Long hotelId,
                                     Long chambreId,
                                     LocalDate debut,
                                     LocalDate fin) {

        // Vérifie d'abord que la chambre est marquée disponible côté hotel-service
        ChambreDto chambre = hotelFeignClient.getChambre(chambreId);
        if (chambre == null || !chambre.isDisponible() || !hotelId.equals(chambre.getHotelId())) {
            return false;
        }

        // Vérifie qu'il n'y a pas déjà une réservation qui chevauche
        boolean dejaReserve = reservationRepository
                .existsByChambreIdAndDateFinAfterAndDateDebutBefore(chambreId, debut, fin);

        return !dejaReserve;
    }
}
