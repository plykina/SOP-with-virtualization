package org.example.analyze;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.WireFormat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;

public final class CaseAnalysisResponse {

    private final long caseId;
    private final int estimatedWorkloadMinutes;
    private final String difficultyLevel;
    private final double readinessScore;

    private CaseAnalysisResponse(Builder builder) {
        this.caseId = builder.caseId;
        this.estimatedWorkloadMinutes = builder.estimatedWorkloadMinutes;
        this.difficultyLevel = builder.difficultyLevel;
        this.readinessScore = builder.readinessScore;
    }

    public static Builder newBuilder() { return new Builder(); }
    public static CaseAnalysisResponse getDefaultInstance() { return new Builder().build(); }

    public static CaseAnalysisResponse parseFrom(byte[] data) {
        try {
            CodedInputStream input = CodedInputStream.newInstance(data);
            Builder builder = newBuilder();
            while (!input.isAtEnd()) {
                int tag = input.readTag();
                if (tag == 0) break;
                int fieldNumber = WireFormat.getTagFieldNumber(tag);
                switch (fieldNumber) {
                    case 1 -> builder.setCaseId(input.readInt64());
                    case 2 -> builder.setEstimatedWorkloadMinutes(input.readInt32());
                    case 3 -> builder.setDifficultyLevel(input.readStringRequireUtf8());
                    case 4 -> builder.setReadinessScore(input.readDouble());
                    default -> input.skipField(tag);
                }
            }
            return builder.build();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to parse CaseAnalysisResponse", ex);
        }
    }

    public byte[] toByteArray() {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            CodedOutputStream coded = CodedOutputStream.newInstance(out);
            if (caseId != 0L) coded.writeInt64(1, caseId);
            if (estimatedWorkloadMinutes != 0) coded.writeInt32(2, estimatedWorkloadMinutes);
            if (!difficultyLevel.isEmpty()) coded.writeString(3, difficultyLevel);
            if (readinessScore != 0.0d) coded.writeDouble(4, readinessScore);
            coded.flush();
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to serialize CaseAnalysisResponse", ex);
        }
    }

    // getters, toString, equals, hashCode
    public long getCaseId() { return caseId; }
    public int getEstimatedWorkloadMinutes() { return estimatedWorkloadMinutes; }
    public String getDifficultyLevel() { return difficultyLevel; }
    public double getReadinessScore() { return readinessScore; }

    @Override
    public String toString() {
        return "CaseAnalysisResponse{" +
                "caseId=" + caseId +
                ", estimatedWorkloadMinutes=" + estimatedWorkloadMinutes +
                ", difficultyLevel='" + difficultyLevel + '\'' +
                ", readinessScore=" + readinessScore +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CaseAnalysisResponse that)) return false;
        return caseId == that.caseId &&
                estimatedWorkloadMinutes == that.estimatedWorkloadMinutes &&
                Double.compare(readinessScore, that.readinessScore) == 0 &&
                Objects.equals(difficultyLevel, that.difficultyLevel);
    }

    @Override
    public int hashCode() {
        return Objects.hash(caseId, estimatedWorkloadMinutes, difficultyLevel, readinessScore);
    }

    public static final class Builder {
        private long caseId;
        private int estimatedWorkloadMinutes;
        private String difficultyLevel = "";
        private double readinessScore;

        private Builder() {}
        public Builder setCaseId(long caseId) { this.caseId = caseId; return this; }
        public Builder setEstimatedWorkloadMinutes(int minutes) { this.estimatedWorkloadMinutes = minutes; return this; }
        public Builder setDifficultyLevel(String level) { this.difficultyLevel = level == null ? "" : level; return this; }
        public Builder setReadinessScore(double score) { this.readinessScore = score; return this; }
        public CaseAnalysisResponse build() { return new CaseAnalysisResponse(this); }
    }
}