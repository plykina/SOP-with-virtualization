package org.example.analyze;

import io.grpc.MethodDescriptor;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Function;

final class ProtoMarshaller<T> implements MethodDescriptor.Marshaller<T> {

    private final Function<byte[], T> parser;
    private final Function<T, byte[]> serializer;

    ProtoMarshaller(Function<byte[], T> parser, Function<T, byte[]> serializer) {
        this.parser = parser;
        this.serializer = serializer;
    }

    @Override
    public InputStream stream(T value) {
        return new ByteArrayInputStream(serializer.apply(value));
    }

    @Override
    public T parse(InputStream stream) {
        try {
            return parser.apply(stream.readAllBytes());
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to parse protobuf payload", ex);
        }
    }
}
