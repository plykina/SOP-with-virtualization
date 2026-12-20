package org.example.analyze;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.WireFormat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;

public final class AnalyzeCaseRequest {

    private final long caseId;
    private final String title;
    private final String description;
    private final String status;
    private final int priority;
    private final String deadline;
    private final long investigatorId;

    private AnalyzeCaseRequest(Builder builder) {
        this.caseId = builder.caseId;
        this.title = builder.title;
        this.description = builder.description;
        this.status = builder.status;
        this.priority = builder.priority;
        this.deadline = builder.deadline;
        this.investigatorId = builder.investigatorId;
    }

    public static Builder newBuilder() { return new Builder(); }
    public static AnalyzeCaseRequest getDefaultInstance() { return new Builder().build(); }

    public static AnalyzeCaseRequest parseFrom(byte[] data) {
        try {
            CodedInputStream input = CodedInputStream.newInstance(data);
            Builder builder = newBuilder();
            while (!input.isAtEnd()) {
                int tag = input.readTag();
                if (tag == 0) break;
                int fieldNumber = WireFormat.getTagFieldNumber(tag);
                switch (fieldNumber) {
                    case 1 -> builder.setCaseId(input.readInt64());
                    case 2 -> builder.setTitle(input.readStringRequireUtf8());
                    case 3 -> builder.setDescription(input.readStringRequireUtf8());
                    case 4 -> builder.setStatus(input.readStringRequireUtf8());
                    case 5 -> builder.setPriority(input.readInt32());
                    case 6 -> builder.setDeadline(input.readStringRequireUtf8());
                    case 7 -> builder.setInvestigatorId(input.readInt64());
                    default -> input.skipField(tag);
                }
            }
            return builder.build();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to parse AnalyzeCaseRequest", ex);
        }
    }

    public byte[] toByteArray() {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            CodedOutputStream coded = CodedOutputStream.newInstance(out);
            if (caseId != 0L) coded.writeInt64(1, caseId);
            if (!title.isEmpty()) coded.writeString(2, title);
            if (!description.isEmpty()) coded.writeString(3, description);
            if (!status.isEmpty()) coded.writeString(4, status);
            if (priority != 0) coded.writeInt32(5, priority);
            if (!deadline.isEmpty()) coded.writeString(6, deadline);
            if (investigatorId != 0L) coded.writeInt64(7, investigatorId);
            coded.flush();
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to serialize AnalyzeCaseRequest", ex);
        }
    }

    // getters, toString, equals, hashCode
    public long getCaseId() { return caseId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public int getPriority() { return priority; }
    public String getDeadline() { return deadline; }
    public long getInvestigatorId() { return investigatorId; }

    @Override
    public String toString() {
        return "AnalyzeCaseRequest{" +
                "caseId=" + caseId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                ", priority=" + priority +
                ", deadline='" + deadline + '\'' +
                ", investigatorId=" + investigatorId +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AnalyzeCaseRequest that)) return false;
        return caseId == that.caseId &&
                priority == that.priority &&
                investigatorId == that.investigatorId &&
                Objects.equals(title, that.title) &&
                Objects.equals(description, that.description) &&
                Objects.equals(status, that.status) &&
                Objects.equals(deadline, that.deadline);
    }

    @Override
    public int hashCode() {
        return Objects.hash(caseId, title, description, status, priority, deadline, investigatorId);
    }

    public static final class Builder {
        private long caseId;
        private String title = "";
        private String description = "";
        private String status = "";
        private int priority;
        private String deadline = "";
        private long investigatorId;

        private Builder() {}
        public Builder setCaseId(long id) { this.caseId = id; return this; }
        public Builder setTitle(String title) { this.title = title == null ? "" : title; return this; }
        public Builder setDescription(String desc) { this.description = desc == null ? "" : desc; return this; }
        public Builder setStatus(String status) { this.status = status == null ? "" : status; return this; }
        public Builder setPriority(int priority) { this.priority = priority; return this; }
        public Builder setDeadline(String deadline) { this.deadline = deadline == null ? "" : deadline; return this; }
        public Builder setInvestigatorId(long id) { this.investigatorId = id; return this; }
        public AnalyzeCaseRequest build() { return new AnalyzeCaseRequest(this); }
    }
}
