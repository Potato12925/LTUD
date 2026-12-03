package com.example.ltud.feature.tutor.model;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a formatted code block inside an AI Tutor message.
 */
public class TutorCodeBlock {

    @NonNull
    private final String comment;
    @NonNull
    private final List<String> lines;

    public TutorCodeBlock(@NonNull String comment, @NonNull List<String> lines) {
        this.comment = comment;
        this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
    }

    @NonNull
    public String getComment() {
        return comment;
    }

    @NonNull
    public List<String> getLines() {
        return lines;
    }

    @NonNull
    public String toPlainText() {
        StringBuilder builder = new StringBuilder();
        if (!comment.isEmpty()) {
            builder.append(comment);
        }
        for (String line : lines) {
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append(line);
        }
        return builder.toString();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TutorCodeBlock)) {
            return false;
        }
        TutorCodeBlock that = (TutorCodeBlock) other;
        return comment.equals(that.comment) && lines.equals(that.lines);
    }

    @Override
    public int hashCode() {
        return Objects.hash(comment, lines);
    }
}
