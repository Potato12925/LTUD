package com.example.ltud.core.components;

import android.content.Context;
import android.content.res.TypedArray;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.example.ltud.R;
import com.example.ltud.core.ui.SystemBarInsets;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;

/**
 * Shared configurable top header bar used across Activities and Fragments.
 * Pure UI component: hosts supply navigation callbacks and avatar binding.
 */
public class AppHeaderView extends LinearLayout {

    /** Strategy callback used by hosts to bind the user avatar into the header image view. */
    public interface AvatarBinder {
        void bind(@NonNull ImageView avatarView, @DrawableRes int fallbackResId);
    }

    private static final int COMPACT_HEIGHT_DP = 56;

    private LinearLayout layoutHeaderContent;
    private ImageButton btnHeaderBack;
    private FrameLayout layoutHeaderBrand;
    private ImageView ivHeaderBrandIcon;
    private TextView tvHeaderOverline;
    private TextView tvHeaderTitle;
    private TextView tvHeaderSubtitle;
    private LinearLayout btnHeaderPill;
    private TextView tvHeaderPill;
    private ImageView ivHeaderPillChevron;
    private ImageButton btnHeaderAction;
    private MaterialButton btnHeaderTextAction;
    private FrameLayout btnHeaderAvatar;
    private ShapeableImageView ivHeaderAvatar;
    private View viewHeaderDivider;

    @DrawableRes
    private int avatarFallbackResId = R.drawable.img_avatar_student;

    public AppHeaderView(@NonNull Context context) {
        super(context);
        init(context, null);
    }

    public AppHeaderView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public AppHeaderView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(@NonNull Context context, @Nullable AttributeSet attrs) {
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.component_app_header, this, true);
        bindViews();
        applyAttributes(context, attrs);
    }

    private void bindViews() {
        layoutHeaderContent = findViewById(R.id.layoutHeaderContent);
        btnHeaderBack = findViewById(R.id.btnHeaderBack);
        layoutHeaderBrand = findViewById(R.id.layoutHeaderBrand);
        ivHeaderBrandIcon = findViewById(R.id.ivHeaderBrandIcon);
        tvHeaderOverline = findViewById(R.id.tvHeaderOverline);
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle);
        btnHeaderPill = findViewById(R.id.btnHeaderPill);
        tvHeaderPill = findViewById(R.id.tvHeaderPill);
        ivHeaderPillChevron = findViewById(R.id.ivHeaderPillChevron);
        btnHeaderAction = findViewById(R.id.btnHeaderAction);
        btnHeaderTextAction = findViewById(R.id.btnHeaderTextAction);
        btnHeaderAvatar = findViewById(R.id.btnHeaderAvatar);
        ivHeaderAvatar = findViewById(R.id.ivHeaderAvatar);
        viewHeaderDivider = findViewById(R.id.viewHeaderDivider);
    }

    private void applyAttributes(@NonNull Context context, @Nullable AttributeSet attrs) {
        @ColorInt int defaultSurface = ContextCompat.getColor(context, R.color.lg_surface);
        @ColorInt int defaultDivider = ContextCompat.getColor(context, R.color.lg_border_card);

        if (attrs == null) {
            applyDefaultContainer(defaultSurface, defaultDivider);
            return;
        }

        TypedArray styled = context.obtainStyledAttributes(attrs, R.styleable.AppHeaderView);
        try {
            applyLeadingAttributes(styled);
            applyTextAttributes(styled);
            applyRightSlotAttributes(styled);
            applyContainerAttributes(context, styled, defaultSurface, defaultDivider);
        } finally {
            styled.recycle();
        }
    }

    private void applyDefaultContainer(@ColorInt int defaultSurface, @ColorInt int defaultDivider) {
        setBackgroundColor(defaultSurface);
        viewHeaderDivider.setVisibility(VISIBLE);
        viewHeaderDivider.setBackgroundColor(defaultDivider);
    }

    private void applyLeadingAttributes(@NonNull TypedArray styled) {
        boolean showBack = styled.getBoolean(R.styleable.AppHeaderView_headerShowBack, false);
        boolean showBrand = styled.getBoolean(R.styleable.AppHeaderView_headerShowBrand, !showBack);

        btnHeaderBack.setVisibility(showBack ? VISIBLE : GONE);
        layoutHeaderBrand.setVisibility(showBrand ? VISIBLE : GONE);

        int backIconRes = styled.getResourceId(R.styleable.AppHeaderView_headerBackIcon, 0);
        if (backIconRes != 0) {
            btnHeaderBack.setImageResource(backIconRes);
        }

        CharSequence backDesc = styled.getText(R.styleable.AppHeaderView_headerBackContentDescription);
        if (!TextUtils.isEmpty(backDesc)) {
            btnHeaderBack.setContentDescription(backDesc);
        }

        int brandIconRes = styled.getResourceId(R.styleable.AppHeaderView_headerBrandIcon, 0);
        if (brandIconRes != 0) {
            ivHeaderBrandIcon.setImageResource(brandIconRes);
        }

        int brandBgRes = styled.getResourceId(R.styleable.AppHeaderView_headerBrandBackground, 0);
        if (brandBgRes != 0) {
            layoutHeaderBrand.setBackgroundResource(brandBgRes);
        }
    }

    private void applyTextAttributes(@NonNull TypedArray styled) {
        setOverline(styled.getText(R.styleable.AppHeaderView_headerOverline));
        setTitle(styled.getText(R.styleable.AppHeaderView_headerTitle));
        setSubtitle(styled.getText(R.styleable.AppHeaderView_headerSubtitle));
    }

    private void applyRightSlotAttributes(@NonNull TypedArray styled) {
        setPillText(styled.getText(R.styleable.AppHeaderView_headerPillText));
        boolean showChevron = styled.getBoolean(R.styleable.AppHeaderView_headerPillShowChevron, false);
        ivHeaderPillChevron.setVisibility(showChevron ? VISIBLE : GONE);

        int actionIconRes = styled.getResourceId(R.styleable.AppHeaderView_headerActionIcon, 0);
        if (actionIconRes != 0) {
            btnHeaderAction.setImageResource(actionIconRes);
            btnHeaderAction.setVisibility(VISIBLE);
        } else {
            btnHeaderAction.setVisibility(GONE);
        }

        CharSequence actionDesc = styled.getText(R.styleable.AppHeaderView_headerActionContentDescription);
        if (!TextUtils.isEmpty(actionDesc)) {
            btnHeaderAction.setContentDescription(actionDesc);
        }

        CharSequence textAction = styled.getText(R.styleable.AppHeaderView_headerTextAction);
        if (!TextUtils.isEmpty(textAction)) {
            btnHeaderTextAction.setText(textAction);
            btnHeaderTextAction.setVisibility(VISIBLE);
        } else {
            btnHeaderTextAction.setVisibility(GONE);
        }

        int fallbackRes = styled.getResourceId(
                R.styleable.AppHeaderView_headerAvatarFallback, R.drawable.img_avatar_student);
        avatarFallbackResId = fallbackRes;
        ivHeaderAvatar.setImageResource(fallbackRes);

        boolean showAvatar = styled.getBoolean(R.styleable.AppHeaderView_headerShowAvatar, false);
        btnHeaderAvatar.setVisibility(showAvatar ? VISIBLE : GONE);
    }

    private void applyContainerAttributes(
            @NonNull Context context,
            @NonNull TypedArray styled,
            @ColorInt int defaultSurface,
            @ColorInt int defaultDivider
    ) {
        int surfaceColor = styled.getColor(
                R.styleable.AppHeaderView_headerSurfaceColor, defaultSurface);
        setBackgroundColor(surfaceColor);

        boolean showDivider = styled.getBoolean(R.styleable.AppHeaderView_headerShowDivider, true);
        viewHeaderDivider.setVisibility(showDivider ? VISIBLE : GONE);

        int dividerColor = styled.getColor(
                R.styleable.AppHeaderView_headerDividerColor, defaultDivider);
        viewHeaderDivider.setBackgroundColor(dividerColor);

        boolean compact = styled.getBoolean(R.styleable.AppHeaderView_headerCompact, false);
        if (compact) {
            int compactPx = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    COMPACT_HEIGHT_DP,
                    context.getResources().getDisplayMetrics()
            );
            layoutHeaderContent.setMinimumHeight(compactPx);
        }
    }

    public void setTitle(@StringRes int resId) {
        setTitle(getContext().getString(resId));
    }

    public void setTitle(@Nullable CharSequence title) {
        boolean hasText = !TextUtils.isEmpty(title);
        tvHeaderTitle.setText(hasText ? title : "");
        tvHeaderTitle.setVisibility(hasText ? VISIBLE : GONE);
    }

    public void setOverline(@Nullable CharSequence overline) {
        boolean hasText = !TextUtils.isEmpty(overline);
        tvHeaderOverline.setText(hasText ? overline : "");
        tvHeaderOverline.setVisibility(hasText ? VISIBLE : GONE);
    }

    public void setSubtitle(@Nullable CharSequence subtitle) {
        boolean hasText = !TextUtils.isEmpty(subtitle);
        tvHeaderSubtitle.setText(hasText ? subtitle : "");
        tvHeaderSubtitle.setVisibility(hasText ? VISIBLE : GONE);
    }

    public void setPillText(@StringRes int resId) {
        setPillText(getContext().getString(resId));
    }

    public void setPillText(@Nullable CharSequence text) {
        boolean hasText = !TextUtils.isEmpty(text);
        tvHeaderPill.setText(hasText ? text : "");
        btnHeaderPill.setVisibility(hasText ? VISIBLE : GONE);
    }

    @NonNull
    public CharSequence getPillText() {
        return tvHeaderPill.getText();
    }

    public void setOnBackClickListener(@Nullable OnClickListener listener) {
        btnHeaderBack.setOnClickListener(listener);
    }

    public void setOnPillClickListener(@Nullable OnClickListener listener) {
        btnHeaderPill.setClickable(listener != null);
        btnHeaderPill.setFocusable(listener != null);
        btnHeaderPill.setOnClickListener(listener);
    }

    public void setOnActionClickListener(@Nullable OnClickListener listener) {
        btnHeaderAction.setOnClickListener(listener);
    }

    public void setOnTextActionClickListener(@Nullable OnClickListener listener) {
        btnHeaderTextAction.setOnClickListener(listener);
    }

    public void setOnAvatarClickListener(@Nullable OnClickListener listener) {
        btnHeaderAvatar.setOnClickListener(listener);
    }

    public void setActionEnabled(boolean enabled) {
        btnHeaderAction.setEnabled(enabled);
    }

    public void setTextActionEnabled(boolean enabled) {
        btnHeaderTextAction.setEnabled(enabled);
    }

    public boolean isAvatarVisible() {
        return btnHeaderAvatar.getVisibility() == VISIBLE;
    }

    public void bindAvatar(@NonNull AvatarBinder binder) {
        if (!isAvatarVisible() || isInEditMode()) {
            return;
        }
        binder.bind(ivHeaderAvatar, avatarFallbackResId);
    }

    /**
     * Applies top status bar and side insets to the inner content row so the header background
     * extends behind the status bar while keeping the bottom divider aligned.
     */
    public void applyTopBarInsets() {
        SystemBarInsets.applyTopBarPadding(layoutHeaderContent);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (ivHeaderAvatar != null) {
            ivHeaderAvatar.setTag(null);
        }
        super.onDetachedFromWindow();
    }
}
