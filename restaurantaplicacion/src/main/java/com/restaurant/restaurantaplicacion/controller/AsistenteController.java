package com.restaurant.restaurantaplicacion.controller;

import com.restaurant.restaurantaplicacion.dto.AsistenteRequestDTO;
import com.restaurant.restaurantaplicacion.dto.AsistenteResponseDTO;
import com.restaurant.restaurantaplicacion.service.AsistenteService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asistente")
@CrossOrigin(origins="*")
public class AsistenteController {

    @Autowired
    private AsistenteService asistenteService;

    @PostMapping
    public AsistenteResponseDTO consultar(
            @RequestBody AsistenteRequestDTO request
    ) {

        String respuesta =
                asistenteService
                        .responderPregunta(
                                request.getPregunta()
                        );

        return new AsistenteResponseDTO(
                respuesta
        );
    }
}