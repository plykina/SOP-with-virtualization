package org.example.analyze;

import io.grpc.BindableService;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.MethodDescriptor;
import io.grpc.ServerServiceDefinition;
import io.grpc.ServiceDescriptor;
import io.grpc.stub.AbstractBlockingStub;
import io.grpc.stub.ClientCalls;
import io.grpc.stub.ServerCalls;
import io.grpc.stub.StreamObserver;

import java.util.function.Function;

public final class CaseAnalyticsGrpc {

    private CaseAnalyticsGrpc() {
    }

    public static final String SERVICE_NAME = "caseanalytics.CaseAnalytics";

    private static final MethodDescriptor<AnalyzeCaseRequest, CaseAnalysisResponse> METHOD_ANALYZE_CASE =
            MethodDescriptor.<AnalyzeCaseRequest, CaseAnalysisResponse>newBuilder()
                    .setType(MethodDescriptor.MethodType.UNARY)
                    .setFullMethodName(MethodDescriptor.generateFullMethodName(SERVICE_NAME, "AnalyzeCase"))
                    .setRequestMarshaller(marshaller(AnalyzeCaseRequest::parseFrom, AnalyzeCaseRequest::toByteArray))
                    .setResponseMarshaller(marshaller(CaseAnalysisResponse::parseFrom, CaseAnalysisResponse::toByteArray))
                    .build();

    public static MethodDescriptor<AnalyzeCaseRequest, CaseAnalysisResponse> getAnalyzeCaseMethod() {
        return METHOD_ANALYZE_CASE;
    }

    public static CaseAnalyticsBlockingStub newBlockingStub(Channel channel) {
        return new CaseAnalyticsBlockingStub(channel, CallOptions.DEFAULT);
    }

    public abstract static class CaseAnalyticsImplBase implements BindableService {
        public void analyzeCase(AnalyzeCaseRequest request, StreamObserver<CaseAnalysisResponse> responseObserver) {
            ServerCalls.asyncUnimplementedUnaryCall(METHOD_ANALYZE_CASE, responseObserver);
        }

        @Override
        public final ServerServiceDefinition bindService() {
            return ServerServiceDefinition.builder(getServiceDescriptor())
                    .addMethod(METHOD_ANALYZE_CASE, ServerCalls.asyncUnaryCall(this::analyzeCase))
                    .build();
        }
    }

    public static final class CaseAnalyticsBlockingStub extends AbstractBlockingStub<CaseAnalyticsBlockingStub> {
        private CaseAnalyticsBlockingStub(Channel channel, CallOptions callOptions) {
            super(channel, callOptions);
        }

        @Override
        protected CaseAnalyticsBlockingStub build(Channel channel, CallOptions callOptions) {
            return new CaseAnalyticsBlockingStub(channel, callOptions);
        }

        public CaseAnalysisResponse analyzeCase(AnalyzeCaseRequest request) {
            return ClientCalls.blockingUnaryCall(getChannel(), METHOD_ANALYZE_CASE, getCallOptions(), request);
        }
    }

    public static ServiceDescriptor getServiceDescriptor() {
        return ServiceDescriptor.newBuilder(SERVICE_NAME)
                .addMethod(METHOD_ANALYZE_CASE)
                .build();
    }

    private static <T> MethodDescriptor.Marshaller<T> marshaller(Function<byte[], T> parser, Function<T, byte[]> serializer) {
        return new ProtoMarshaller<>(parser, serializer);
    }
}
