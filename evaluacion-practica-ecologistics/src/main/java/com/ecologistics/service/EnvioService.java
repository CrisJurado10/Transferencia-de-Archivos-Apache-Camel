package com.ecologistics.service;

import com.ecologistics.model.Envio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class EnvioService {

    private static final Logger logger = LoggerFactory.getLogger(EnvioService.class);
    private final List<Envio> envios = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(3);

    /**
     * Obtiene todos los envíos
     */
    public List<Envio> obtenerTodos() {
        logger.info("Obteniendo todos los envíos. Total: {}", envios.size());
        return new ArrayList<>(envios);
    }

    /**
     * Obtiene un envío por ID
     */
    public Optional<Envio> obtenerPorId(String id) {
        logger.info("Buscando envío con ID: {}", id);
        return envios.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst();
    }

    /**
     * Registra un nuevo envío
     */
    public Envio crear(Envio envio) {
        if (envio.getId() == null || envio.getId().isEmpty()) {
            // Generar ID automático
            String newId = String.format("%03d", idCounter.incrementAndGet());
            envio.setId(newId);
        }
        envios.add(envio);
        logger.info("Nuevo envío creado: {}", envio);
        return envio;
    }

    /**
     * Carga los envíos iniciales desde la transformación Camel
     */
    public void cargarEnvios(List<Envio> enviosIniciales) {
        envios.clear();
        envios.addAll(enviosIniciales);
        logger.info("Envíos cargados: {} registros procesados", envios.size());
    }

    /**
     * Obtiene el tamaño actual de envíos
     */
    public int getTotalEnvios() {
        return envios.size();
    }
}
