package org.example.reservationservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "hotel-service", url = "http://localhost:8081") // adapte le port si besoin
public interface HotelFeignClient {

    @GetMapping("/chambres/{id}")
    ChambreDto getChambre(@PathVariable("id") Long id);
}
