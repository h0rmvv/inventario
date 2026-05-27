package com.vetnova.Inventario.controller;

import com.vetnova.Inventario.dto.MovimientoStockDTO;
import com.vetnova.Inventario.dto.ProductoRequestDTO;
import com.vetnova.Inventario.dto.ProductoResponseDTO;
import com.vetnova.Inventario.service.InventarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/inventario")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService inventarioService;

    @PostMapping("/productos")
    public ResponseEntity<ProductoResponseDTO> crearProducto(@Valid @RequestBody ProductoRequestDTO requestDTO) {
        log.info("REST request para crear producto: {}", requestDTO.getSku());
        ProductoResponseDTO response = inventarioService.crearProducto(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/productos")
    public ResponseEntity<List<ProductoResponseDTO>> obtenerTodosLosProductos() {
        log.info("REST request para obtener todos los productos");
        List<ProductoResponseDTO> response = inventarioService.obtenerTodosLosProductos();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<ProductoResponseDTO> obtenerProductoPorId(@PathVariable Long id) {
        log.info("REST request para obtener producto con ID: {}", id);
        ProductoResponseDTO response = inventarioService.obtenerProductoPorId(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/stock/agregar")
    public ResponseEntity<Void> agregarStock(@Valid @RequestBody MovimientoStockDTO movimientoStockDTO) {
        log.info("REST request para agregar stock al producto ID: {}", movimientoStockDTO.getIdProducto());
        inventarioService.agregarStock(movimientoStockDTO);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/stock/descontar")
    public ResponseEntity<Void> descontarStock(@Valid @RequestBody MovimientoStockDTO movimientoStockDTO) {
        log.info("REST request para descontar stock al producto ID: {}", movimientoStockDTO.getIdProducto());
        inventarioService.descontarStock(movimientoStockDTO);
        return ResponseEntity.ok().build();
    }
}
