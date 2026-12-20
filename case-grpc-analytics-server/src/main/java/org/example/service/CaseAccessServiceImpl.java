package org.example.service;

import io.grpc.stub.StreamObserver;
import org.example.grpc.AccessCheckRequest;
import org.example.grpc.AccessCheckResponse;
import org.example.grpc.CaseAccessServiceGrpc;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CaseAccessServiceImpl extends CaseAccessServiceGrpc.CaseAccessServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(CaseAccessServiceImpl.class);

    @Override
    public void checkAccess(AccessCheckRequest request,
                            StreamObserver<AccessCheckResponse> responseObserver) {
        int caseLevel = request.getCaseSecurityLevel();
        String userPosition = request.getUserPosition();
        int userLevel = positionToLevel(userPosition);
        boolean granted = userLevel >= caseLevel;
        String reason = granted ? "Access allowed" : "Insufficient security level";

        log.info("gRPC запрос: проверка доступа к делу (caseSecurityLevel={}, userPosition={})",
                caseLevel, userPosition);

        AccessCheckResponse response = AccessCheckResponse.newBuilder()
                .setGranted(granted)
                .build();

        log.info("gRPC ответ: caseId={}, userId={}, granted={}",
                request.getCaseId(), request.getUserId(), granted);

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private int positionToLevel(String position) {
        return switch (position) {
            case "CITIZEN" -> 0;
            case "JOURNALIST" -> 1;
            case "INVESTIGATOR" -> 2;
            case "CASE_OFFICER" -> 3;
            case "POLICE_CHIEF" -> 4;
            default -> 0;
        };
    }
}