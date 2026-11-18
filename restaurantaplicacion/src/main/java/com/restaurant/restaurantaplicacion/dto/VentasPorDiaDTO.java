package com.restaurant.restaurantaplicacion.dto;

import org.springframework.data.jpa.repository.Query;

import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class VentasPorDiaDTO {

    private String fecha;
    private Double totalVentas;

}