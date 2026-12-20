package org.example.config;

import org.example.analyze.CaseAnalyticsGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {
    private static final Logger log = LoggerFactory.getLogger(GrpcClientConfig.class);

    private final String grpcHost;
    private final int grpcPort;
    private ManagedChannel managedChannel;

    public GrpcClientConfig(
            @Value("${grpc.client.case-analytics.host:localhost}") String grpcHost,
            @Value("${grpc.client.case-analytics.port:9090}") int grpcPort
    ) {
        this.grpcHost = grpcHost;
        this.grpcPort = grpcPort;
    }

    @Bean
    public ManagedChannel managedChannel() {
        managedChannel = ManagedChannelBuilder
                .forAddress(grpcHost, grpcPort)
                .usePlaintext()
                .build();
        return managedChannel;
    }

    @Bean
    public CaseAnalyticsGrpc.CaseAnalyticsBlockingStub caseAnalyticsStub(ManagedChannel channel) {
        log.info("Creating REAL gRPC blocking stub for channel: {}", channel);
        return CaseAnalyticsGrpc.newBlockingStub(channel);
    }

    @PreDestroy
    public void shutdown() {
        if (managedChannel != null && !managedChannel.isShutdown()) {
            managedChannel.shutdown();
        }
    }
}
