package org.example.config;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.example.service.CaseAccessServiceImpl;
import org.example.service.CaseAnalyticsServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

@Component
public class GrpcServerLifecycle implements SmartLifecycle {
    private static final Logger log = LoggerFactory.getLogger(GrpcServerLifecycle.class);
    private final CaseAnalyticsServiceImpl caseAnalyticsService;
    private final int grpcPort;
    private volatile boolean running;
    private Server server;

    public GrpcServerLifecycle(
            CaseAnalyticsServiceImpl caseAnalyticsService,
            @Value("${grpc.server.port:9090}") int grpcPort
    ) {
        this.caseAnalyticsService = caseAnalyticsService;
        this.grpcPort = grpcPort;
    }

    @Override
    public synchronized void start() {
        if (running) return;
        try {
            server = ServerBuilder.forPort(grpcPort)
                    .addService(new CaseAccessServiceImpl())
                    .addService(caseAnalyticsService)
                    .build()
                    .start();

            running = true;
            log.info("gRPC server started successfully on port {}", grpcPort);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to start gRPC server on port " + grpcPort, ex);
        }
    }

    @Override
    public synchronized void stop() {
        if (server != null) {
            server.shutdown();
            server = null;
        }
        running = false;
    }

    @Override
    public void stop(Runnable callback) {
        stop();
        callback.run();
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE;
    }
}
