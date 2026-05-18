package com.angrybirds.entities;

import com.angrybirds.graphics.TextureCache;
import com.angrybirds.physics.PhysicsWorld;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;

public class Pig {
    public enum State { ON_SLINGSHOT, FLYING, HIT }

    private Body body;
    private Texture texture;
    private float radius;
    private State state;
    private Vector2 visualPosition;

    public Pig(PhysicsWorld physicsWorld, float x, float y, float radius) {
        this.radius = radius;
        this.body = physicsWorld.createBirdBody(x, y, radius);
        this.body.setUserData(this);
        this.body.setActive(false); // Disable physics until launched
        this.state = State.ON_SLINGSHOT;
        this.visualPosition = new Vector2(x, y);

        // Create a pig texture so the launched unit appears as a pig
        final int r = (int) radius;
        final int size = r * 2 + 2;
        final String key = "pig:" + r;
        this.texture = TextureCache.get(key, () -> {
            Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            int center = r + 1;

            // Main body - pink circle
            pixmap.setColor(new Color(1.0f, 0.75f, 0.85f, 1.0f));
            pixmap.fillCircle(center, center, r);

            // Snout
            pixmap.setColor(new Color(0.95f, 0.65f, 0.75f, 1.0f));
            pixmap.fillCircle(center, center - r / 3, (int) (r * 0.4f));

            // Snout nostrils
            pixmap.setColor(Color.BLACK);
            int nostrilRadius = Math.max(1, (int) (r * 0.08f));
            pixmap.fillCircle(center - (int) (r * 0.15f), center - r / 3, nostrilRadius);
            pixmap.fillCircle(center + (int) (r * 0.15f), center - r / 3, nostrilRadius);

            // Eyes
            int eyeRadius = Math.max(1, (int) (r * 0.15f));
            pixmap.setColor(Color.BLACK);
            pixmap.fillCircle(center - (int) (r * 0.3f), center + (int) (r * 0.2f), eyeRadius);
            pixmap.fillCircle(center + (int) (r * 0.3f), center + (int) (r * 0.2f), eyeRadius);

            // Eye highlights
            pixmap.setColor(Color.WHITE);
            int highlightRadius = Math.max(1, (int) (r * 0.06f));
            pixmap.fillCircle(center - (int) (r * 0.25f), center + (int) (r * 0.25f), highlightRadius);
            pixmap.fillCircle(center + (int) (r * 0.35f), center + (int) (r * 0.25f), highlightRadius);

            // Ears
            pixmap.setColor(new Color(1.0f, 0.75f, 0.85f, 1.0f));
            int earRadius = Math.max(1, (int) (r * 0.2f));
            pixmap.fillCircle(center - (int) (r * 0.4f), center + (int) (r * 0.7f), earRadius);
            pixmap.fillCircle(center + (int) (r * 0.4f), center + (int) (r * 0.7f), earRadius);

            // Inner ear
            pixmap.setColor(new Color(1.0f, 0.85f, 0.95f, 1.0f));
            pixmap.fillCircle(center - (int) (r * 0.4f), center + (int) (r * 0.7f), Math.max(1, (int) (r * 0.1f)));
            pixmap.fillCircle(center + (int) (r * 0.4f), center + (int) (r * 0.7f), Math.max(1, (int) (r * 0.1f)));

            // Outline
            pixmap.setColor(Color.BLACK);
            pixmap.drawCircle(center, center, r);

            Texture t = new Texture(pixmap);
            pixmap.dispose();
            return t;
        });
    }

    public void update() {
        if (state == State.FLYING || state == State.HIT) {
            visualPosition.set(body.getPosition().x * PhysicsWorld.PPM, body.getPosition().y * PhysicsWorld.PPM);
        }
    }

    public void draw(SpriteBatch batch) {
        float x = visualPosition.x - radius;
        float y = visualPosition.y - radius;
        float rotation = body.getAngle() * MathUtils.radiansToDegrees;

        batch.draw(texture, x, y, radius, radius, radius * 2, radius * 2, 1, 1, rotation, 0, 0, texture.getWidth(), texture.getHeight(), false, false);
    }

    public void launch(Vector2 impulse) {
        state = State.FLYING;
        body.setActive(true);
        Vector2 applied = new Vector2(impulse).scl(1f / PhysicsWorld.PPM);
        body.applyLinearImpulse(applied, body.getWorldCenter(), true);
    }

    public boolean isStopped() {
        return state == State.FLYING && body.getLinearVelocity().len() < 0.25f;
    }

    public boolean isOutOfBounds(float width, float height) {
        return visualPosition.x < -80 || visualPosition.x > width + 120 || visualPosition.y < -80 || visualPosition.y > height + 160;
    }

    public void setVisualPosition(float x, float y) {
        this.visualPosition.set(x, y);
        if (state == State.ON_SLINGSHOT) {
            body.setTransform(x / PhysicsWorld.PPM, y / PhysicsWorld.PPM, 0);
        }
    }

    public Vector2 getVisualPosition() {
        return visualPosition;
    }

    public float getRadius() {
        return radius;
    }

    public Body getBody() {
        return body;
    }

    public State getState() {
        return state;
    }

    public void dispose() {
        // Texture is cached; do not dispose per instance
    }
}
