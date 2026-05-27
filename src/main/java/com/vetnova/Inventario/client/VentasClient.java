package com.vetnova.Inventario.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "ventas-service", url = "${ventas.service.url:http://localhost:8082}", path = "/api/v1/ventas")
public interface VentasClient {

    @PostMapping("/alertas/stock-critico/{productoId}")
    void notificarStockCritico(@PathVariable("productoId") Long productoId);
}
