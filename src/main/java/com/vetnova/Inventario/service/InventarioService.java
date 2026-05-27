package com.vetnova.Inventario.service;

import com.vetnova.Inventario.dto.MovimientoStockDTO;
import com.vetnova.Inventario.dto.ProductoRequestDTO;
import com.vetnova.Inventario.dto.ProductoResponseDTO;

import java.util.List;

public interface InventarioService {
    ProductoResponseDTO crearProducto(ProductoRequestDTO requestDTO);
    ProductoResponseDTO obtenerProductoPorId(Long id);
    List<ProductoResponseDTO> obtenerTodosLosProductos();
    void agregarStock(MovimientoStockDTO movimientoStockDTO);
    void descontarStock(MovimientoStockDTO movimientoStockDTO);
}
