package com.empresa.guias.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String COLA_PRINCIPAL = "cola1.guias";
    public static final String COLA_ERRORES = "cola2.errores";
    public static final String EXCHANGE_PRINCIPAL = "guias.exchange";
    public static final String DLX_EXCHANGE = "errores.exchange";
    public static final String ROUTING_KEY_PRINCIPAL = "guia.routing.key";

    // 1. Crear el Exchange Principal y el Dead Letter Exchange (DLX)
    @Bean
    public DirectExchange principalExchange() {
        return new DirectExchange(EXCHANGE_PRINCIPAL);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX_EXCHANGE);
    }

    // 2. Crear la Cola 2 (Errores)
    @Bean
    public Queue colaErrores() {
        return QueueBuilder.durable(COLA_ERRORES).build();
    }

    // 3. Crear la Cola 1 (Principal) vinculada al DLX
    @Bean
    public Queue colaPrincipal() {
        return QueueBuilder.durable(COLA_PRINCIPAL)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                // Opcional: puedes definir un routing key específico para el DLQ
                .withArgument("x-dead-letter-routing-key", COLA_ERRORES) 
                .build();
    }

    // 4. Bindings (Vincular colas con exchanges)
    @Bean
    public Binding bindingPrincipal(Queue colaPrincipal, DirectExchange principalExchange) {
        return BindingBuilder.bind(colaPrincipal).to(principalExchange).with(ROUTING_KEY_PRINCIPAL);
    }

    @Bean
    public Binding bindingErrores(Queue colaErrores, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(colaErrores).to(deadLetterExchange).with(COLA_ERRORES);
    }

    // 5. Conversor para enviar objetos Java como JSON
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}