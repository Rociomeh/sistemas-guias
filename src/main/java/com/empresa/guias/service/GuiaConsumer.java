package com.empresa.guias.service;

import com.empresa.guias.config.RabbitMQConfig;
import com.empresa.guias.model.GuiaDespacho;
import com.empresa.guias.repository.GuiaDespachoRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GuiaConsumer {

    @Autowired
    private GuiaDespachoRepository repository;

    @RabbitListener(queues = RabbitMQConfig.COLA_PRINCIPAL)
    public void consumirGuia(GuiaDespacho guia) throws Exception {
        System.out.println("Consumidor: Recibiendo mensaje de Cola 1 -> " + guia.getTransportista());

        // LÓGICA PARA PROBAR LA COLA 2 (DLQ):
        // Si el transportista dice "ERROR", simulamos un fallo del sistema.
        if ("ERROR".equalsIgnoreCase(guia.getTransportista())) {
            System.err.println("¡Error detectado! Rechazando mensaje. Pasará a la Cola 2.");
            throw new Exception("Error simulado para enviar a la Dead Letter Queue");
        }

        // Si todo está bien, guardamos en la base de datos Oracle
        guia.setEstado("PROCESADO_OK");
        repository.save(guia);
        System.out.println("Consumidor: Guía guardada en Oracle exitosamente.");
    }
}