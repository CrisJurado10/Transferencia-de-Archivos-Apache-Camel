package com.ecologistics.camel;

import com.ecologistics.model.Envio;
import com.ecologistics.service.EnvioService;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.dataformat.csv.CsvDataFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Apache Camel Route que implementa los patrones:
 * - File Transfer: Lee archivos CSV desde el sistema local
 * - Transform: Convierte CSV a JSON/POJO
 * - Log: Muestra trazas de cada etapa
 */
@Component
public class EnviosCamelRoute extends RouteBuilder {

    private static final Logger logger = LoggerFactory.getLogger(EnviosCamelRoute.class);

    @Autowired
    private EnvioService envioService;

    @Override
    public void configure() throws Exception {
        logger.info("[CAMEL] Configurando rutas de Apache Camel...");

        // ============================================================================
        // RUTA 1: FILE TRANSFER - Lee envios.csv del directorio local
        // Patrón clásico: Monitorea cambios en archivos locales
        // ============================================================================
        from("file:./data?fileName=envios.csv&noop=true&readLock=none")
                .routeId("file-transfer-route")
                .log("[FILE TRANSFER] Iniciando lectura del archivo CSV...")
                .to("direct:procesarEnvios");

        // Alternativa para ejecución inicial (sin necesidad de crear carpeta data)
        from("timer://carga-inicial?repeatCount=1&delay=2000")
                .routeId("carga-inicial-route")
                .process(exchange -> {
                    logger.info("[FILE TRANSFER] Cargando archivos CSV local...");
                    // Leer el archivo CSV
                    java.nio.file.Path csvPath = java.nio.file.Paths.get("envios.csv");
                    if (java.nio.file.Files.exists(csvPath)) {
                        String csvContent = new String(java.nio.file.Files.readAllBytes(csvPath));
                        exchange.getIn().setBody(csvContent);
                    } else {
                        logger.warn("[FILE TRANSFER] Archivo envios.csv no encontrado en raíz");
                    }
                })
                .choice()
                    .when(exchange -> {
                        String body = exchange.getIn().getBody(String.class);
                        return body != null && !body.isEmpty();
                    })
                    .to("direct:procesarEnvios")
                .end();

        // ============================================================================
        // RUTA 2: TRANSFORM - Convierte CSV a JSON/POJO (patrón Transform)
        // ============================================================================
        from("direct:procesarEnvios")
                .routeId("transform-route")
                .log("[TRANSFORM] Parseando contenido CSV...")
                .process(exchange -> {
                    String csvContent = exchange.getIn().getBody(String.class);
                    List<Envio> envios = parsearCSV(csvContent);

                    logger.info("[TRANSFORM] CSV parseado: {} registros encontrados", envios.size());

                    for (Envio envio : envios) {
                        logger.info("[TRANSFORM] Registro transformado: {}", envio);
                    }

                    exchange.getIn().setBody(envios);
                })
                .to("direct:cargarEnvios");

        // ============================================================================
        // RUTA 3: Cargar envíos en el servicio
        // ============================================================================
        from("direct:cargarEnvios")
                .routeId("load-envios-route")
                .process(exchange -> {
                    @SuppressWarnings("unchecked")
                    List<Envio> envios = exchange.getIn().getBody(List.class);
                    envioService.cargarEnvios(envios);
                    logger.info("[LOAD] {} envíos cargados en el servicio", envios.size());
                })
                .log("[INFO] Archivo cargado con ${body.size()} registros.")
                .log("[INFO] Datos transformados a formato JSON.")
                .log("[INFO] API iniciada en puerto 8081.");
    }

    /**
     * Parser manual de CSV a objetos Envio
     * Formato esperado: id_envio,cliente,direccion,estado
     */
    private List<Envio> parsearCSV(String csvContent) {
        List<Envio> envios = new ArrayList<>();
        String[] lineas = csvContent.split("\n");

        for (int i = 1; i < lineas.length; i++) { // Omitir header
            String linea = lineas[i].trim();
            if (linea.isEmpty()) continue;

            String[] campos = linea.split(",");
            if (campos.length >= 4) {
                String id = campos[0].trim();
                String cliente = campos[1].trim();
                String direccion = campos[2].trim();
                String estado = campos[3].trim();

                envios.add(new Envio(id, cliente, direccion, estado));
            }
        }

        return envios;
    }
}
