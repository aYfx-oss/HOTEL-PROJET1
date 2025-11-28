package org.example.reservationservice.controllers;

import org.example.reservationservice.controllers.dto.CreateReservationRequest;
import org.example.reservationservice.entities.Reservation;
import org.example.reservationservice.services.ReservationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public Reservation create(@RequestBody CreateReservationRequest request) {
        return reservationService.createReservation(
                request.getClientId(),
                request.getHotelId(),
                request.getChambreId(),
                request.getDateDebut(),
                request.getDateFin()
        );
    }

    @DeleteMapping("/{id}")
    public void cancel(@PathVariable Long id) {
        reservationService.cancelReservation(id);
    }
}
