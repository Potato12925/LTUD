package com.example.ltud.feature.tutor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.ltud.feature.tutor.TutorTextFormatter.TextRange;

import org.junit.Test;

import java.util.List;

public class TutorTextFormatterTest {

    @Test
    public void findTokenRanges_handlesEmptyAndMultipleOccurrences() {
        assertTrue(TutorTextFormatter.findTokenRanges("", "dp[w]").isEmpty());
        assertTrue(TutorTextFormatter.findTokenRanges("some text", null).isEmpty());
        assertTrue(TutorTextFormatter.findTokenRanges("some text", "").isEmpty());

        List<TextRange> ranges = TutorTextFormatter.findTokenRanges("dp[w] = dp[w] + 1", "dp[w]");
        assertEquals(2, ranges.size());
        assertEquals(0, ranges.get(0).start);
        assertEquals(5, ranges.get(0).end);
        assertEquals(8, ranges.get(1).start);
        assertEquals(13, ranges.get(1).end);
    }

    @Test
    public void findKeywordRanges_respectsWordBoundaries() {
        String codeLine = "for w in range(W, weight[i] - 1, -1):";
        List<TextRange> forMatches = TutorTextFormatter.findKeywordRanges(codeLine, "for");
        List<TextRange> inMatches = TutorTextFormatter.findKeywordRanges(codeLine, "in");

        assertEquals(1, forMatches.size());
        assertEquals(0, forMatches.get(0).start);
        assertEquals(3, forMatches.get(0).end);

        assertEquals(1, inMatches.size());
        assertEquals(6, inMatches.get(0).start);
        assertEquals(8, inMatches.get(0).end);
    }

    @Test
    public void findKeywordRanges_ignoresSubstringsInsideIdentifiers() {
        String line = "format(print(index_in_map))";
        assertTrue(TutorTextFormatter.findKeywordRanges(line, "for").isEmpty());
        assertTrue(TutorTextFormatter.findKeywordRanges(line, "in").isEmpty());
    }
}
