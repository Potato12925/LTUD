package com.example.ltud;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.ltud.core.components.AppHeaderView;
import com.example.ltud.feature.home.MainActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(AndroidJUnit4.class)
public class SharedNavigationUiTest {

    @Test
    public void createTabIntent_roundTripsTargetTabId() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        Intent subjectsIntent = MainActivity.createTabIntent(context, R.id.nav_subjects);
        Intent profileIntent = MainActivity.createTabIntent(context, R.id.nav_profile);
        Intent emptyIntent = new Intent();

        assertEquals(R.id.nav_subjects, MainActivity.getRequestedTab(subjectsIntent));
        assertEquals(R.id.nav_profile, MainActivity.getRequestedTab(profileIntent));
        assertEquals(0, MainActivity.getRequestedTab(emptyIntent));
        assertEquals(0, MainActivity.getRequestedTab(null));
    }

    @Test
    public void appHeaderView_programmaticStateAndBoundaryGuards() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
            context.setTheme(R.style.Theme_LTUD);
            AppHeaderView header = new AppHeaderView(context);

            assertFalse(header.isAvatarVisible());

            AtomicBoolean binderInvoked = new AtomicBoolean(false);
            header.bindAvatar((avatarView, fallbackResId) -> binderInvoked.set(true));
            assertFalse(binderInvoked.get());

            header.setTitle("Test Header");
            assertEquals(View.VISIBLE, header.findViewById(R.id.tvHeaderTitle).getVisibility());
            header.setTitle(null);
            assertEquals(View.GONE, header.findViewById(R.id.tvHeaderTitle).getVisibility());

            header.setPillText("CS202");
            assertEquals(View.VISIBLE, header.findViewById(R.id.btnHeaderPill).getVisibility());
            assertEquals("CS202", header.getPillText().toString());
            header.setPillText("");
            assertEquals(View.GONE, header.findViewById(R.id.btnHeaderPill).getVisibility());

            header.setOnPillClickListener(v -> {});
            assertTrue(header.findViewById(R.id.btnHeaderPill).isClickable());
            header.setOnPillClickListener(null);
            assertFalse(header.findViewById(R.id.btnHeaderPill).isClickable());
            assertFalse(header.findViewById(R.id.btnHeaderPill).isFocusable());

            header.setActionEnabled(false);
            header.setTextActionEnabled(true);
            assertFalse(header.findViewById(R.id.btnHeaderAction).isEnabled());
            assertTrue(header.findViewById(R.id.btnHeaderTextAction).isEnabled());
        });
    }
}
