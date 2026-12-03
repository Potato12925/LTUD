package com.example.ltud.feature.tutor.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TutorModelsTest {

    @Test
    public void tutorCodeBlock_formatsPlainTextAndDefensivelyCopiesLines() {
        List<String> sourceLines = new ArrayList<>(Arrays.asList("for w in range(W):", "    dp[w] = 1"));
        TutorCodeBlock withComment = new TutorCodeBlock("// Reverse loop", sourceLines);
        sourceLines.clear();

        assertEquals(2, withComment.getLines().size());
        assertEquals("// Reverse loop\nfor w in range(W):\n    dp[w] = 1", withComment.toPlainText());

        TutorCodeBlock noComment = new TutorCodeBlock("", Collections.singletonList("x = 1"));
        assertEquals("x = 1", noComment.toPlainText());

        TutorCodeBlock empty = new TutorCodeBlock("", Collections.emptyList());
        assertEquals("", empty.toPlainText());
    }

    @Test
    public void tutorMessage_factoriesPopulateExpectedFieldsAndEquality() {
        TutorMessage divider = TutorMessage.dateDivider("d1", "Today");
        assertEquals(TutorMessage.Sender.DATE_DIVIDER, divider.getSender());
        assertNull(divider.getAuthorName());
        assertFalse(divider.isRead());

        TutorMessage user = TutorMessage.user("u1", "Why reverse?", "14:32", true);
        assertEquals(TutorMessage.Sender.USER, user.getSender());
        assertEquals("14:32", user.getTimestampText());
        assertTrue(user.isRead());

        List<String> tokens = new ArrayList<>(Collections.singletonList("dp[w]"));
        TutorMessage ai = TutorMessage.aiBuilder("a1", "Because of reuse")
                .author("Socratic AI", "Tutor")
                .tip("Check dp[w]", tokens)
                .build();
        tokens.clear();

        assertEquals(TutorMessage.Sender.AI, ai.getSender());
        assertEquals("Socratic AI", ai.getAuthorName());
        assertEquals(1, ai.getTipHighlightTokens().size());

        TutorMessage duplicateAi = TutorMessage.aiBuilder("a1", "Because of reuse")
                .author("Socratic AI", "Tutor")
                .tip("Check dp[w]", Collections.singletonList("dp[w]"))
                .build();
        assertEquals(ai, duplicateAi);
        assertEquals(ai.hashCode(), duplicateAi.hashCode());
    }

    @Test
    public void microSessionStep_basicAndBuilderPreserveDefaults() {
        MicroSessionStep basic = MicroSessionStep.basic(2, "Step 2", "Body");
        assertEquals(2, basic.getStepNumber());
        assertNull(basic.getBadgeText());
        assertTrue(basic.getPiles().isEmpty());

        List<MicroSessionPile> piles = new ArrayList<>(
                Collections.singletonList(new MicroSessionPile("7", "top", true)));
        MicroSessionStep rich = MicroSessionStep.builder(1, "Step 1", "Body")
                .badgeText("Core")
                .piles(piles)
                .tip("Sorted", "tails")
                .build();
        piles.clear();

        assertEquals("Core", rich.getBadgeText());
        assertEquals(1, rich.getPiles().size());
        assertTrue(rich.getPiles().get(0).isHighlighted());
    }
}
