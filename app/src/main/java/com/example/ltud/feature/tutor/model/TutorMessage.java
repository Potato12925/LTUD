package com.example.ltud.feature.tutor.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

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

    public TutorMessage(
            @NonNull String id,
            @NonNull Sender sender,
            @Nullable String authorName,
            @Nullable String authorRole,
            @NonNull String content,
            @Nullable String tipText,
            @NonNull List<String> tipHighlightTokens,
            @Nullable TutorCodeBlock codeBlock,
            @Nullable String footerMeta,
            @Nullable TutorMicroSessionLink microSessionLink,
            @Nullable String timestampText,
            boolean read) {
        this.id = id;
        this.sender = sender;
        this.authorName = authorName;
        this.authorRole = authorRole;
        this.content = content;
        this.tipText = tipText;
        this.tipHighlightTokens = Collections.unmodifiableList(tipHighlightTokens);
        this.codeBlock = codeBlock;
        this.footerMeta = footerMeta;
        this.microSessionLink = microSessionLink;
        this.timestampText = timestampText;
        this.read = read;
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
}
