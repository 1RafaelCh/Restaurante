package com.restaurant.restaurantaplicacion.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClienteFrecuenteDTO {

    private String nombreCliente;
    private Long cantidadPedidos;
}