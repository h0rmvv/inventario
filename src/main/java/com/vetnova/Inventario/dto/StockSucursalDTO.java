package com.vetnova.Inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockSucursalDTO {
    private Long id;
    private Long idSucursal;
    private Integer cantidad;
    private Integer stockMinimo;
}
