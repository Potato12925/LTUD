package com.example.ltud.feature.welcome;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ltud.R;

import java.util.Random;

public class KnowledgeOrbView extends View {
    private static final int NODE_COUNT = 1200;
    private static final int CONNECTED_NODE_COUNT = 450;
    private static final int CONNECTION_LIMIT = 750;
    private static final int MAX_ALPHA = 255;
    private static final long SPHERE_SEED = 114L;
    private static final long CONNECTION_SEED = 115L;
    private static final long ROTATION_DURATION_MS = 36000L;

    private static final float SPHERE_RADIUS = 105f;
    private static final float CONNECTION_DISTANCE = 30f;
    private static final float CONNECTION_PROBABILITY_THRESHOLD = 0.38f;
    private static final float ORB_RADIUS_RATIO = 0.76f;
    private static final float OUTER_GLOW_SCALE = 1.6f;
    private static final float INNER_GLOW_SCALE = 0.4f;
    private static final float PULSE_FREQUENCY = 14f;
    private static final float PULSE_AMPLITUDE = 0.06f;
    private static final float INITIAL_ROTATION_X = 0.14f;
    private static final float MAX_ROTATION_X = 1.3f;
    private static final float DRAG_SENSITIVITY = 0.008f;
    private static final float HALO_SCALE = 2.2f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] nodeX = new float[NODE_COUNT];
    private final float[] nodeY = new float[NODE_COUNT];
    private final float[] nodeZ = new float[NODE_COUNT];
    private final int[] nodeColors = new int[NODE_COUNT];
    private final float[] projectedX = new float[NODE_COUNT];
    private final float[] projectedY = new float[NODE_COUNT];
    private final float[] projectedZ = new float[NODE_COUNT];
    private final float[] pointRadius = new float[NODE_COUNT];
    private final int[] connectionFirst = new int[CONNECTION_LIMIT];
    private final int[] connectionSecond = new int[CONNECTION_LIMIT];
    private final int[] connectionColors = new int[CONNECTION_LIMIT];
    private final int[] palette;
    private final ValueAnimator rotationAnimator;
    private final float density;
    private final int heroBackgroundColor;

    private RadialGradient outerGlow;
    private RadialGradient innerGlow;
    private float rotationY;
    private float rotationX = INITIAL_ROTATION_X;
    private float baseRotationY;
    private float lastTouchX;
    private float lastTouchY;
    private boolean dragging;
    private int connectionCount;
    private float corePulse = 1f;

    public KnowledgeOrbView(@NonNull Context context) {
        this(context, null);
    }

    public KnowledgeOrbView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public KnowledgeOrbView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setClipToOutline(true);
        density = getResources().getDisplayMetrics().density;
        heroBackgroundColor = ContextCompat.getColor(context, R.color.welcome_hero_background);
        palette = new int[]{
                ContextCompat.getColor(context, R.color.welcome_blue),
                ContextCompat.getColor(context, R.color.welcome_cyan),
                ContextCompat.getColor(context, R.color.welcome_rose),
                ContextCompat.getColor(context, R.color.welcome_amber),
                ContextCompat.getColor(context, R.color.welcome_mint),
                ContextCompat.getColor(context, R.color.welcome_glow_inner)
        };
        generateSphere();
        generateConnections();

        rotationAnimator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2));
        rotationAnimator.setDuration(ROTATION_DURATION_MS);
        rotationAnimator.setRepeatCount(ValueAnimator.INFINITE);
        rotationAnimator.setInterpolator(new LinearInterpolator());
        rotationAnimator.addUpdateListener(animator -> {
            float phase = (float) animator.getAnimatedValue();
            corePulse = 1f + (float) Math.sin(phase * PULSE_FREQUENCY) * PULSE_AMPLITUDE;
            if (!dragging) {
                rotationY = baseRotationY + phase;
            }
            invalidate();
        });
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    private void generateSphere() {
        Random random = new Random(SPHERE_SEED);
        for (int index = 0; index < NODE_COUNT; index++) {
            double theta = random.nextDouble() * Math.PI * 2;
            double phi = Math.acos(2 * random.nextDouble() - 1);
            float nodeRadius = SPHERE_RADIUS
                    * (0.35f + 0.65f * (float) Math.sqrt(random.nextDouble()));
            nodeX[index] = nodeRadius * (float) (Math.sin(phi) * Math.cos(theta));
            nodeY[index] = nodeRadius * (float) (Math.sin(phi) * Math.sin(theta));
            nodeZ[index] = nodeRadius * (float) Math.cos(phi);
            nodeColors[index] = palette[random.nextInt(palette.length)];
        }
    }

    private void generateConnections() {
        Random random = new Random(CONNECTION_SEED);
        float maxDistanceSquared = CONNECTION_DISTANCE * CONNECTION_DISTANCE;
        for (int first = 0; first < CONNECTED_NODE_COUNT && connectionCount < CONNECTION_LIMIT; first++) {
            for (int second = first + 1;
                 second < CONNECTED_NODE_COUNT && connectionCount < CONNECTION_LIMIT; second++) {
                float dx = nodeX[first] - nodeX[second];
                float dy = nodeY[first] - nodeY[second];
                float dz = nodeZ[first] - nodeZ[second];
                float distanceSquared = dx * dx + dy * dy + dz * dz;
                if (distanceSquared < maxDistanceSquared
                        && random.nextFloat() > CONNECTION_PROBABILITY_THRESHOLD) {
                    connectionFirst[connectionCount] = first;
                    connectionSecond[connectionCount] = second;
                    connectionColors[connectionCount] = nodeColors[first];
                    connectionCount++;
                }
            }
        }
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        if (width <= 0 || height <= 0) {
            return;
        }
        float radius = Math.min(width, height) * ORB_RADIUS_RATIO;
        outerGlow = new RadialGradient(width / 2f, height / 2f, radius * OUTER_GLOW_SCALE,
                ContextCompat.getColor(getContext(), R.color.welcome_glow_outer),
                Color.TRANSPARENT, Shader.TileMode.CLAMP);
        innerGlow = new RadialGradient(width / 2f, height / 2f, radius * INNER_GLOW_SCALE,
                ContextCompat.getColor(getContext(), R.color.welcome_glow_inner),
                Color.TRANSPARENT, Shader.TileMode.CLAMP);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!rotationAnimator.isRunning()) {
            rotationAnimator.start();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        rotationAnimator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width <= 0f || height <= 0f) {
            return;
        }
        float radius = Math.min(width, height) * ORB_RADIUS_RATIO;
        projectNodes(width, height, radius);

        canvas.drawColor(heroBackgroundColor);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(outerGlow);
        paint.setAlpha(MAX_ALPHA);
        canvas.drawCircle(width / 2f, height / 2f, radius * OUTER_GLOW_SCALE, paint);
        paint.setShader(null);

        drawConnections(canvas);
        drawParticles(canvas);

        paint.setAlpha(MAX_ALPHA);
        paint.setShader(innerGlow);
        canvas.drawCircle(width / 2f, height / 2f, radius * INNER_GLOW_SCALE * corePulse, paint);
        paint.setShader(null);
    }

    private void projectNodes(float width, float height, float radius) {
        float sinY = (float) Math.sin(rotationY);
        float cosY = (float) Math.cos(rotationY);
        float sinX = (float) Math.sin(rotationX);
        float cosX = (float) Math.cos(rotationX);
        for (int index = 0; index < NODE_COUNT; index++) {
            float rotatedX = nodeX[index] * cosY + nodeZ[index] * sinY;
            float rotatedZ = -nodeX[index] * sinY + nodeZ[index] * cosY;
            float rotatedY = nodeY[index] * cosX - rotatedZ * sinX;
            rotatedZ = nodeY[index] * sinX + rotatedZ * cosX;
            float perspective = 1f + rotatedZ / (SPHERE_RADIUS * 12f);
            projectedX[index] = width / 2f + rotatedX / SPHERE_RADIUS * radius * perspective;
            projectedY[index] = height / 2f + rotatedY / SPHERE_RADIUS * radius * perspective;
            projectedZ[index] = rotatedZ / SPHERE_RADIUS;
            pointRadius[index] = (0.9f + (projectedZ[index] + 1f) * 0.4f) * density;
        }
    }

    private void drawConnections(@NonNull Canvas canvas) {
        paint.setShader(null);
        paint.setStrokeWidth(density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int index = 0; index < connectionCount; index++) {
            int first = connectionFirst[index];
            int second = connectionSecond[index];
            int depthAlpha = (int) (12 + 65 * Math.max(0f, (projectedZ[first] + projectedZ[second] + 2f) / 4f));
            paint.setColor(connectionColors[index]);
            paint.setAlpha(depthAlpha);
            canvas.drawLine(projectedX[first], projectedY[first], projectedX[second],
                    projectedY[second], paint);
        }
        paint.setAlpha(MAX_ALPHA);
    }

    private void drawParticles(@NonNull Canvas canvas) {
        for (int index = 0; index < NODE_COUNT; index++) {
            paint.setShader(null);
            paint.setColor(nodeColors[index]);
            int depthAlpha = (int) (55 + 200 * (projectedZ[index] + 1f) / 2f);
            if (index % 3 == 0) {
                paint.setAlpha(depthAlpha / 5);
                canvas.drawCircle(projectedX[index], projectedY[index], pointRadius[index] * HALO_SCALE, paint);
            }
            paint.setAlpha(depthAlpha);
            canvas.drawCircle(projectedX[index], projectedY[index], pointRadius[index], paint);
        }
        paint.setAlpha(MAX_ALPHA);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                dragging = true;
                return true;
            case MotionEvent.ACTION_MOVE:
                rotationY += (event.getX() - lastTouchX) * DRAG_SENSITIVITY / density;
                rotationX += (event.getY() - lastTouchY) * DRAG_SENSITIVITY / density;
                rotationX = Math.max(-MAX_ROTATION_X, Math.min(MAX_ROTATION_X, rotationX));
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                baseRotationY = rotationY;
                if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                    performClick();
                }
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
