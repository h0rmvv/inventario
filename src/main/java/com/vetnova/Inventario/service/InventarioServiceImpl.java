package com.vetnova.Inventario.service;

import com.vetnova.Inventario.dto.MovimientoStockDTO;
import com.vetnova.Inventario.dto.ProductoRequestDTO;
import com.vetnova.Inventario.dto.ProductoResponseDTO;
import com.vetnova.Inventario.dto.StockSucursalDTO;
import com.vetnova.Inventario.exception.InsufficientStockException;
import com.vetnova.Inventario.exception.ResourceNotFoundException;
import com.vetnova.Inventario.model.Producto;
import com.vetnova.Inventario.model.StockSucursal;
import com.vetnova.Inventario.repository.ProductoRepository;
import com.vetnova.Inventario.repository.StockSucursalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventarioServiceImpl implements InventarioService {

    private final ProductoRepository productoRepository;
    private final StockSucursalRepository stockSucursalRepository;

    @Override
    @Transactional
    public ProductoResponseDTO crearProducto(ProductoRequestDTO requestDTO) {
        log.info("Creando nuevo producto con SKU: {}", requestDTO.getSku());

        if (productoRepository.findBySku(requestDTO.getSku()).isPresent()) {
            log.error("Error de validación de negocio: Ya existe un producto con el SKU {}", requestDTO.getSku());
            throw new IllegalArgumentException("Ya existe un producto con el SKU proporcionado.");
        }

        Producto producto = Producto.builder()
                .sku(requestDTO.getSku())
                .nombre(requestDTO.getNombre())
                .descripcion(requestDTO.getDescripcion())
                .precio(requestDTO.getPrecio())
                .stockSucursales(new ArrayList<>())
                .build();

        Producto productoGuardado = productoRepository.save(producto);
        log.info("Producto creado exitosamente con ID: {}", productoGuardado.getId());

        return mapToResponseDTO(productoGuardado);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponseDTO obtenerProductoPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));
        return mapToResponseDTO(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> obtenerTodosLosProductos() {
        return productoRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void agregarStock(MovimientoStockDTO movimientoStockDTO) {
        log.info("Agregando stock para el producto ID: {} en sucursal ID: {}",
                movimientoStockDTO.getIdProducto(), movimientoStockDTO.getIdSucursal());

        Producto producto = productoRepository.findById(movimientoStockDTO.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado."));

        StockSucursal stock = stockSucursalRepository
                .findByProductoIdAndIdSucursal(producto.getId(), movimientoStockDTO.getIdSucursal())
                .orElseGet(() -> {
                    log.info("Creando nuevo registro de stock para el producto ID: {} en sucursal ID: {}",
                            producto.getId(), movimientoStockDTO.getIdSucursal());
                    return StockSucursal.builder()
                            .producto(producto)
                            .idSucursal(movimientoStockDTO.getIdSucursal())
                            .cantidad(0)
                            .stockMinimo(10) // Valor por defecto o se podría pasar en el DTO
                            .build();
                });

        stock.setCantidad(stock.getCantidad() + movimientoStockDTO.getCantidad());
        stockSucursalRepository.save(stock);
        log.info("Stock agregado exitosamente. Nueva cantidad: {}", stock.getCantidad());
    }

    @Override
    @Transactional
    public void descontarStock(MovimientoStockDTO movimientoStockDTO) {
        log.info("Descontando stock para el producto ID: {} en sucursal ID: {}",
                movimientoStockDTO.getIdProducto(), movimientoStockDTO.getIdSucursal());

        StockSucursal stock = stockSucursalRepository
                .findByProductoIdAndIdSucursal(movimientoStockDTO.getIdProducto(), movimientoStockDTO.getIdSucursal())
                .orElseThrow(() -> new ResourceNotFoundException("Stock no encontrado para el producto en la sucursal indicada."));

        if (stock.getCantidad() < movimientoStockDTO.getCantidad()) {
            log.error("Stock insuficiente. Disponible: {}, Requerido: {}", stock.getCantidad(), movimientoStockDTO.getCantidad());
            throw new InsufficientStockException("Stock insuficiente para el producto en la sucursal indicada.");
        }

        stock.setCantidad(stock.getCantidad() - movimientoStockDTO.getCantidad());
        stockSucursalRepository.save(stock);
        log.info("Stock descontado exitosamente. Nueva cantidad: {}", stock.getCantidad());
    }

    private ProductoResponseDTO mapToResponseDTO(Producto producto) {
        List<StockSucursalDTO> stockList = producto.getStockSucursales() != null ?
                producto.getStockSucursales().stream()
                        .map(s -> StockSucursalDTO.builder()
                                .id(s.getId())
                                .idSucursal(s.getIdSucursal())
                                .cantidad(s.getCantidad())
                                .stockMinimo(s.getStockMinimo())
                                .build())
                        .collect(Collectors.toList())
                : new ArrayList<>();

        return ProductoResponseDTO.builder()
                .id(producto.getId())
                .sku(producto.getSku())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .precio(producto.getPrecio())
                .stockSucursales(stockList)
                .build();
    }
}
