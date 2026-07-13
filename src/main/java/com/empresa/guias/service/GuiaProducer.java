package com.empresa.guias.service;

import com.empresa.guias.config.RabbitMQConfig;
import com.empresa.guias.model.GuiaDespacho;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GuiaProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void enviarGuia(GuiaDespacho guia) {
        // Enviamos el objeto a la Cola 1 a través del Exchange
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_PRINCIPAL, 
                RabbitMQConfig.ROUTING_KEY_PRINCIPAL, 
                guia
        );
        System.out.println("Productor: Mensaje enviado a la Cola 1 -> " + guia.getTransportista());
    }
}