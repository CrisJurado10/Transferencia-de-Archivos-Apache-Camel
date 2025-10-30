package com.ecologistics.controller;

import com.ecologistics.model.Envio;
import com.ecologistics.service.EnvioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/envios")
@Tag(name = "Envíos API", description = "API REST para gestión de envíos de EcoLogistics")
public class EnvioController {

    private static final Logger logger = LoggerFactory.getLogger(EnvioController.class);

    @Autowired
    private EnvioService envioService;

    /**
     * GET /envios - Obtiene todos los envíos
     */
    @GetMapping
    @Operation(summary = "Obtener todos los envíos", description = "Devuelve la lista completa de envíos registrados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de envíos obtenida exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Envio.class)))
    })
    public ResponseEntity<List<Envio>> obtenerTodos() {
        logger.info("[API] GET /envios - Listando todos los envíos");
        List<Envio> envios = envioService.obtenerTodos();
        logger.info("[API] Respuesta: {} envíos encontrados", envios.size());
        return ResponseEntity.ok(envios);
    }

    /**
     * GET /envios/{id} - Obtiene un envío específico por ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener envío por ID", description = "Devuelve un envío específico mediante su identificador")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Envío encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Envio.class))),
            @ApiResponse(responseCode = "404", description = "Envío no encontrado")
    })
    public ResponseEntity<Envio> obtenerPorId(@PathVariable String id) {
        logger.info("[API] GET /envios/{} - Buscando envío por ID", id);
        return envioService.obtenerPorId(id)
                .map(envio -> {
                    logger.info("[API] Envío encontrado: {}", envio);
                    return ResponseEntity.ok(envio);
                })
                .orElseGet(() -> {
                    logger.warn("[API] Envío no encontrado con ID: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    /**
     * POST /envios - Registra un nuevo envío
     */
    @PostMapping
    @Operation(summary = "Crear nuevo envío", description = "Registra un nuevo envío en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Envío creado exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Envio.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    public ResponseEntity<Envio> crear(@RequestBody Envio envio) {
        logger.info("[API] POST /envios - Creando nuevo envío: {}", envio);
        Envio envioCreado = envioService.crear(envio);
        logger.info("[API] Envío creado exitosamente con ID: {}", envioCreado.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(envioCreado);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Verifica el estado de la API")
    public String health() {
        logger.info("[API] Health check - API operativa");
        return "API de EcoLogistics operativa. Total de envíos: " + envioService.getTotalEnvios();
    }
}
