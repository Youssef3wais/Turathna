package com.turathna.discovery.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DiscoveryMessagingConfiguration {

    public static final String EXCHANGE = "turathna.posts.exchange";
    public static final String ROUTING_KEY = "post.approved";
    public static final String QUEUE = "discovery.post-approved.queue";
    public static final String DEAD_LETTER_EXCHANGE = "turathna.posts.dlx";
    public static final String DEAD_LETTER_QUEUE = "discovery.post-approved.dlq";

    @Bean
    JacksonJsonMessageConverter postApprovedEventMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    DirectExchange postExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue approvedPostQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(ROUTING_KEY)
                .build();
    }

    @Bean
    Queue approvedPostDeadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    @Bean
    Binding approvedPostBinding(
            @Qualifier("approvedPostQueue") Queue approvedPostQueue,
            @Qualifier("postExchange") DirectExchange postExchange) {
        return BindingBuilder.bind(approvedPostQueue)
                .to(postExchange)
                .with(ROUTING_KEY);
    }

    @Bean
    Binding approvedPostDeadLetterBinding(
            @Qualifier("approvedPostDeadLetterQueue") Queue approvedPostDeadLetterQueue,
            @Qualifier("deadLetterExchange") DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(approvedPostDeadLetterQueue)
                .to(deadLetterExchange)
                .with(ROUTING_KEY);
    }
}
