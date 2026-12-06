package com.example.ltud.feature.subjects;

import com.example.ltud.R;
import com.example.ltud.feature.subjects.SubjectsFragment.SubjectItem;
import com.example.ltud.feature.subjects.SubjectsFragment.SubjectStats;
import com.example.ltud.feature.subjects.SubjectsFragment.SubjectVisualStyle;

import java.util.Arrays;
import java.util.List;

/**
 * Temporary mock subjects payload matching the future local/backend subject list structure.
 */
final class MockSubjectsData {

    private static final SubjectItem[] MOCK_SUBJECTS = {
            new SubjectItem(
                    "CS202",
                    R.string.subject_cs202_name,
                    new SubjectStats(4, 3, 18, 78),
                    new SubjectVisualStyle(
                            R.drawable.ic_subject_dsa,
                            R.drawable.bg_icon_box_primary,
                            R.color.color_primary_deep,
                            false
                    )
            ),
            new SubjectItem(
                    "MATH204",
                    R.string.subject_math204_name,
                    new SubjectStats(3, 1, 14, 92),
                    new SubjectVisualStyle(
                            R.drawable.ic_subject_math,
                            R.drawable.bg_icon_box_mastered,
                            R.color.lg_mastered,
                            true
                    )
            ),
            new SubjectItem(
                    "CS201",
                    R.string.subject_cs201_name,
                    new SubjectStats(4, 5, 22, 64),
                    new SubjectVisualStyle(
                            R.drawable.ic_subject_cpu,
                            R.drawable.bg_icon_box_fragile,
                            R.color.lg_fragile_text,
                            false
                    )
            ),
            new SubjectItem(
                    "CS301",
                    R.string.subject_cs301_name,
                    new SubjectStats(3, 2, 16, 85),
                    new SubjectVisualStyle(
                            R.drawable.ic_subject_db,
                            R.drawable.bg_icon_box_blue,
                            R.color.color_primary_deep,
                            false
                    )
            )
    };

    private MockSubjectsData() {
    }

    static List<SubjectItem> getDefaultSubjects() {
        return Arrays.asList(MOCK_SUBJECTS);
    }
}
