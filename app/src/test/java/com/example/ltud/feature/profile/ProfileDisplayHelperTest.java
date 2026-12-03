package com.example.ltud.feature.profile;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ProfileDisplayHelperTest {

    @Test
    public void formatCompactAffiliation_extractsAcronymAndMajor() {
        String result = ProfileDisplayHelper.formatCompactAffiliation(
                "Học viện CNBCVT (PTIT) - CNTT",
                "CNTT • PTIT"
        );
        assertEquals("CNTT • PTIT", result);
    }

    @Test
    public void formatCompactAffiliation_withoutParentheses_usesSchoolName() {
        String result = ProfileDisplayHelper.formatCompactAffiliation(
                "ĐH Bách Khoa - Khoa học Máy tính",
                "CNTT • PTIT"
        );
        assertEquals("Khoa học Máy tính • ĐH Bách Khoa", result);
    }

    @Test
    public void formatCompactAffiliation_multipleDelimiters_splitsOnLastDelimiter() {
        String result = ProfileDisplayHelper.formatCompactAffiliation(
                "ĐH Quốc gia - TP.HCM (VNU) - CNTT",
                "CNTT • PTIT"
        );
        assertEquals("CNTT • VNU", result);
    }

    @Test
    public void formatCompactAffiliation_emptyParentheses_usesSchoolName() {
        String result = ProfileDisplayHelper.formatCompactAffiliation(
                "ĐH Công nghệ () - CNTT",
                "CNTT • PTIT"
        );
        assertEquals("CNTT • ĐH Công nghệ ()", result);
    }

    @Test
    public void formatCompactAffiliation_withoutDash_returnsTrimmedInput() {
        String result = ProfileDisplayHelper.formatCompactAffiliation(
                "  ĐH Công nghệ  ",
                "CNTT • PTIT"
        );
        assertEquals("ĐH Công nghệ", result);
    }

    @Test
    public void formatCompactAffiliation_blankOrNull_returnsFallback() {
        assertEquals("CNTT • PTIT", ProfileDisplayHelper.formatCompactAffiliation(null, "CNTT • PTIT"));
        assertEquals("CNTT • PTIT", ProfileDisplayHelper.formatCompactAffiliation("   ", "CNTT • PTIT"));
    }
}
