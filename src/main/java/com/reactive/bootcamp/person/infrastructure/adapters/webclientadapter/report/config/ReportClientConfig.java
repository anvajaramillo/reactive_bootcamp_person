package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.config;

import io.netty.channel.ChannelOption;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

@Configuration
@EnableConfigurationProperties(ReportProperties.class)
public class ReportClientConfig {

    private static final String CONNECTION_POOL_NAME = "report";
    private static final int MAX_CONNECTIONS = 10;
    private static final int MAX_PENDING_REQUESTS = 1000;

    @Bean
    public WebClient reportWebClient(ReportProperties properties) {
        ConnectionProvider connectionProvider = ConnectionProvider.builder(CONNECTION_POOL_NAME)
                .maxConnections(MAX_CONNECTIONS)
                .pendingAcquireMaxCount(MAX_PENDING_REQUESTS)
                .build();

        HttpClient httpClient = HttpClient.create(connectionProvider)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, (int) properties.timeout().toMillis())
                .responseTimeout(properties.timeout());

        return WebClient.builder()
                .baseUrl(properties.baseUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}