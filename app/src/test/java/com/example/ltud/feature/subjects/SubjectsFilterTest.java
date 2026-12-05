package com.example.ltud.feature.subjects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.ltud.R;
import com.example.ltud.feature.subjects.SubjectsFragment.SubjectItem;

import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubjectsFilterTest {

    private static SubjectsFragment.TitleResolver stubTitles() {
        Map<Integer, String> titles = new HashMap<>();
        titles.put(R.string.subject_cs202_name, "Cấu trúc Dữ liệu & Giải thuật");
        titles.put(R.string.subject_math204_name, "Xác suất Thống kê & Học máy");
        titles.put(R.string.subject_cs201_name, "Kiến trúc Máy tính & HĐH");
        titles.put(R.string.subject_cs301_name, "Cơ sở Dữ liệu Quan hệ");
        return item -> titles.getOrDefault(item.titleRes, "");
    }

    @Test
    public void filterAndSortSubjects_blankQueryPreservesOriginalOrder() {
        List<SubjectItem> source = MockSubjectsData.getDefaultSubjects();

        List<SubjectItem> result = SubjectsFragment.filterAndSortSubjects(
                source, "   ", false, stubTitles());

        assertEquals(4, result.size());
        assertEquals("CS202", result.get(0).code);
        assertEquals("MATH204", result.get(1).code);
        assertEquals("CS201", result.get(2).code);
        assertEquals("CS301", result.get(3).code);
    }

    @Test
    public void filterAndSortSubjects_matchesCodeAndTitleCaseInsensitively() {
        List<SubjectItem> source = MockSubjectsData.getDefaultSubjects();

        List<SubjectItem> byCode = SubjectsFragment.filterAndSortSubjects(
                source, "math", false, stubTitles());
        assertEquals(1, byCode.size());
        assertEquals("MATH204", byCode.get(0).code);

        List<SubjectItem> byTitle = SubjectsFragment.filterAndSortSubjects(
                source, "dữ liệu", false, stubTitles());
        assertEquals(2, byTitle.size());
        assertEquals("CS202", byTitle.get(0).code);
        assertEquals("CS301", byTitle.get(1).code);

        List<SubjectItem> unmatched = SubjectsFragment.filterAndSortSubjects(
                source, "nonexistent", false, stubTitles());
        assertTrue(unmatched.isEmpty());
    }

    @Test
    public void filterAndSortSubjects_sortsByCoverageDescendingWithoutMutatingInput() {
        List<SubjectItem> source = MockSubjectsData.getDefaultSubjects();

        List<SubjectItem> sorted = SubjectsFragment.filterAndSortSubjects(
                source, null, true, stubTitles());

        assertEquals("MATH204", sorted.get(0).code);
        assertEquals("CS301", sorted.get(1).code);
        assertEquals("CS202", sorted.get(2).code);
        assertEquals("CS201", sorted.get(3).code);
        assertEquals("CS202", source.get(0).code);
    }
}
