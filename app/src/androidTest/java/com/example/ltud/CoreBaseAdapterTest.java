package com.example.ltud;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.ltud.core.base.BaseAdapter;
import com.example.ltud.databinding.ItemWelcomeFeatureBinding;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

/** Exercises the single-row base without adding a production adapter for sample data. */
@RunWith(AndroidJUnit4.class)
public class CoreBaseAdapterTest {
    private static final class ExampleAdapter extends BaseAdapter<String, ItemWelcomeFeatureBinding> {
        private static final DiffUtil.ItemCallback<String> DIFF = new DiffUtil.ItemCallback<String>() {
            @Override public boolean areItemsTheSame(@NonNull String oldItem,
                    @NonNull String newItem) { return oldItem.equals(newItem); }
            @Override public boolean areContentsTheSame(@NonNull String oldItem,
                    @NonNull String newItem) { return oldItem.equals(newItem); }
        };
        private final AtomicReference<String> clicked;

        ExampleAdapter(AtomicReference<String> clicked) {
            super(DIFF);
            this.clicked = clicked;
        }
        @NonNull @Override protected ItemWelcomeFeatureBinding createBinding(
                @NonNull LayoutInflater inflater, @NonNull ViewGroup parent) {
            return ItemWelcomeFeatureBinding.inflate(inflater, parent, false);
        }
        @Override protected void bind(@NonNull ItemWelcomeFeatureBinding binding,
                                      @NonNull String item) {
            binding.tvFeatureTitle.setText(item);
            binding.getRoot().setOnClickListener(view -> clicked.set(item));
        }
    }

    @Test public void holderBindsSubmittedItemAndEmitsCurrentItem() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        AtomicReference<String> clicked = new AtomicReference<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            ExampleAdapter adapter = new ExampleAdapter(clicked);
            adapter.submitList(Collections.singletonList("first"));
            FrameLayout parent = new FrameLayout(context);
            BaseAdapter.BaseViewHolder<ItemWelcomeFeatureBinding> holder =
                    adapter.onCreateViewHolder(parent, 0);
            adapter.onBindViewHolder(holder, 0);
            assertEquals("first", holder.binding.tvFeatureTitle.getText().toString());
            holder.itemView.performClick();
            assertEquals("first", clicked.get());
        });
    }
}
