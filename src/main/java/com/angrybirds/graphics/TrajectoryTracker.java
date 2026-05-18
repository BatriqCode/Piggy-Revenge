package com.angrybirds.graphics;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

public class TrajectoryTracker {
    private List<Vector2> trailPoints;
    private static final int MAX_TRAIL_POINTS = 100;
    private static final float TRAIL_POINT_DISTANCE = 8f; // Add point every 8 pixels
    private float lastTrailX;
    private float lastTrailY;

    public void addTrailPoint(float x, float y) {
        if (trailPoints.isEmpty() ||
                Math.hypot(x - lastTrailX, y - lastTrailY) > TRAIL_POINT_DISTANCE) {
            if (trailPoints.size() >= MAX_TRAIL_POINTS) {
                trailPoints.remove(0); // Remove oldest point
            }
            trailPoints.add(new Vector2(x, y));
            lastTrailX = x;
            lastTrailY = y;
        }
    }

    public TrajectoryTracker() {
        this.trailPoints = new ArrayList<>();
    }

    public void drawPredictionLine(ShapeRenderer shapeRenderer, Vector2 anchor, Vector2 birdPos) {
        if (anchor == null || birdPos == null) return;

        float dirX = anchor.x - birdPos.x;
        float dirY = anchor.y - birdPos.y;
        float pullLen = (float) Math.hypot(dirX, dirY);
        if (pullLen < 2f) return;

        float normX = dirX / pullLen;
        float normY = dirY / pullLen;
        float predictLen = Math.min(pullLen * 2.2f, 240f);

        float step = 12f;
        for (float t = 0f; t <= predictLen; t += step) {
            float alpha = 0.2f + (1f - (t / predictLen)) * 0.6f;
            shapeRenderer.setColor(0.2f, 1f, 0.2f, alpha);
            float x = birdPos.x + normX * t;
            float y = birdPos.y + normY * t;
            shapeRenderer.circle(x, y, 3f);
        }
    }

    public void clear() {
        trailPoints.clear();
    }

    public List<Vector2> getTrailPoints() {
        return new ArrayList<>(trailPoints);
    }

    public void drawTrail(ShapeRenderer shapeRenderer) {
        if (trailPoints.size() < 2) return;

        shapeRenderer.setColor(1f, 0.2f, 0.2f, 0.8f); // Red color, semi-transparent

        for (int i = 0; i < trailPoints.size(); i++) {
            Vector2 point = trailPoints.get(i);
            // Draw circle, fade out older points
            float alpha = 0.3f + (i / (float) trailPoints.size()) * 0.5f;
            shapeRenderer.setColor(1f, 0.3f, 0.3f, alpha);
            shapeRenderer.circle(point.x, point.y, 3f);
        }
    }

    public boolean hasTrail() {
        return !trailPoints.isEmpty();
    }
}
