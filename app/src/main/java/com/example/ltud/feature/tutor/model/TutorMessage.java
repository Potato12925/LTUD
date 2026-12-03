package com.example.ltud.feature.tutor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a single item in the AI Tutor conversation timeline.
 */
public class TutorMessage {

    public enum Sender {
        DATE_DIVIDER,
        USER,
        AI
    }

    @NonNull
    private final String id;
    @NonNull
    private final Sender sender;
    @Nullable
    private final String authorName;
    @Nullable
    private final String authorRole;
    @NonNull
    private final String content;
    @Nullable
    private final String tipText;
    @NonNull
    private final List<String> tipHighlightTokens;
    @Nullable
    private final TutorCodeBlock codeBlock;
    @Nullable
    private final String footerMeta;
    @Nullable
    private final TutorMicroSessionLink microSessionLink;
    @Nullable
    private final String timestampText;
    private final boolean read;

    private TutorMessage(@NonNull Builder builder) {
        this.id = builder.id;
        this.sender = builder.sender;
        this.authorName = builder.authorName;
        this.authorRole = builder.authorRole;
        this.content = builder.content;
        this.tipText = builder.tipText;
        this.tipHighlightTokens = Collections.unmodifiableList(new ArrayList<>(builder.tipHighlightTokens));
        this.codeBlock = builder.codeBlock;
        this.footerMeta = builder.footerMeta;
        this.microSessionLink = builder.microSessionLink;
        this.timestampText = builder.timestampText;
        this.read = builder.read;
    }

    @NonNull
    public static TutorMessage dateDivider(@NonNull String id, @NonNull String label) {
        return new Builder(id, Sender.DATE_DIVIDER, label).build();
    }

    @NonNull
    public static TutorMessage user(
            @NonNull String id,
            @NonNull String content,
            @Nullable String timestampText,
            boolean read) {
        return new Builder(id, Sender.USER, content)
                .timestampText(timestampText)
                .read(read)
                .build();
    }

    @NonNull
    public static Builder aiBuilder(@NonNull String id, @NonNull String content) {
        return new Builder(id, Sender.AI, content);
    }

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public Sender getSender() {
        return sender;
    }

    @Nullable
    public String getAuthorName() {
        return authorName;
    }

    @Nullable
    public String getAuthorRole() {
        return authorRole;
    }

    @NonNull
    public String getContent() {
        return content;
    }

    @Nullable
    public String getTipText() {
        return tipText;
    }

    @NonNull
    public List<String> getTipHighlightTokens() {
        return tipHighlightTokens;
    }

    @Nullable
    public TutorCodeBlock getCodeBlock() {
        return codeBlock;
    }

    @Nullable
    public String getFooterMeta() {
        return footerMeta;
    }

    @Nullable
    public TutorMicroSessionLink getMicroSessionLink() {
        return microSessionLink;
    }

    @Nullable
    public String getTimestampText() {
        return timestampText;
    }

    public boolean isRead() {
        return read;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TutorMessage)) {
            return false;
        }
        TutorMessage that = (TutorMessage) other;
        return read == that.read
                && id.equals(that.id)
                && sender == that.sender
                && Objects.equals(authorName, that.authorName)
                && Objects.equals(authorRole, that.authorRole)
                && content.equals(that.content)
                && Objects.equals(tipText, that.tipText)
                && tipHighlightTokens.equals(that.tipHighlightTokens)
                && Objects.equals(codeBlock, that.codeBlock)
                && Objects.equals(footerMeta, that.footerMeta)
                && Objects.equals(microSessionLink, that.microSessionLink)
                && Objects.equals(timestampText, that.timestampText);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                id, sender, authorName, authorRole, content, tipText,
                tipHighlightTokens, codeBlock, footerMeta, microSessionLink,
                timestampText, read);
    }

    /**
     * Fluent builder for constructing {@link TutorMessage} instances without telescoping nulls.
     */
    public static final class Builder {
        @NonNull
        private final String id;
        @NonNull
        private final Sender sender;
        @NonNull
        private final String content;
        @Nullable
        private String authorName;
        @Nullable
        private String authorRole;
        @Nullable
        private String tipText;
        @NonNull
        private List<String> tipHighlightTokens = Collections.emptyList();
        @Nullable
        private TutorCodeBlock codeBlock;
        @Nullable
        private String footerMeta;
        @Nullable
        private TutorMicroSessionLink microSessionLink;
        @Nullable
        private String timestampText;
        private boolean read;

        public Builder(@NonNull String id, @NonNull Sender sender, @NonNull String content) {
            this.id = id;
            this.sender = sender;
            this.content = content;
        }

        @NonNull
        public Builder author(@Nullable String authorName, @Nullable String authorRole) {
            this.authorName = authorName;
            this.authorRole = authorRole;
            return this;
        }

        @NonNull
        public Builder tip(@Nullable String tipText, @NonNull List<String> highlightTokens) {
            this.tipText = tipText;
            this.tipHighlightTokens = highlightTokens;
            return this;
        }

        @NonNull
        public Builder codeBlock(@Nullable TutorCodeBlock codeBlock) {
            this.codeBlock = codeBlock;
            return this;
        }

        @NonNull
        public Builder footerMeta(@Nullable String footerMeta) {
            this.footerMeta = footerMeta;
            return this;
        }

        @NonNull
        public Builder microSessionLink(@Nullable TutorMicroSessionLink microSessionLink) {
            this.microSessionLink = microSessionLink;
            return this;
        }

        @NonNull
        public Builder timestampText(@Nullable String timestampText) {
            this.timestampText = timestampText;
            return this;
        }

        @NonNull
        public Builder read(boolean read) {
            this.read = read;
            return this;
        }

        @NonNull
        public TutorMessage build() {
            return new TutorMessage(this);
        }
    }
}
