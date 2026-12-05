package com.example.ltud.core.ui;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Adds system bar and IME insets to a view's initial XML padding or margins without accumulating them. */
public final class SystemBarInsets {
    private SystemBarInsets() {
    }

    public static void applyToPadding(@NonNull View view) {
        applyPaddingInsets(view, WindowInsetsCompat.Type.systemBars(), true, true);
    }

    public static void applyTopBarPadding(@NonNull View view) {
        applyPaddingInsets(view, WindowInsetsCompat.Type.systemBars(), true, false);
    }

    public static void applyBottomBarPadding(@NonNull View view) {
        applyPaddingInsets(view, WindowInsetsCompat.Type.systemBars(), false, true);
    }

    public static void applyBottomAndImePadding(@NonNull View view) {
        int typeMask = WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime();
        applyPaddingInsets(view, typeMask, false, true);
    }

    public static void applyBottomEndMargin(@NonNull View view) {
        ViewGroup.LayoutParams rawParams = view.getLayoutParams();
        if (!(rawParams instanceof ViewGroup.MarginLayoutParams)) {
            return;
        }
        ViewGroup.MarginLayoutParams initial = (ViewGroup.MarginLayoutParams) rawParams;
        int baseRightMargin = initial.rightMargin;
        int baseBottomMargin = initial.bottomMargin;
        ViewCompat.setOnApplyWindowInsetsListener(view, (target, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) target.getLayoutParams();
            lp.rightMargin = baseRightMargin + bars.right;
            lp.bottomMargin = baseBottomMargin + bars.bottom;
            target.setLayoutParams(lp);
            return windowInsets;
        });
    }

    private static void applyPaddingInsets(
            @NonNull View view,
            int insetTypeMask,
            boolean includeTop,
            boolean includeBottom
    ) {
        int left = view.getPaddingLeft();
        int top = view.getPaddingTop();
        int right = view.getPaddingRight();
        int bottom = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (target, windowInsets) -> {
            Insets insets = windowInsets.getInsets(insetTypeMask);
            target.setPadding(
                    left + insets.left,
                    includeTop ? top + insets.top : top,
                    right + insets.right,
                    includeBottom ? bottom + insets.bottom : bottom
            );
            return windowInsets;
        });
    }
}
