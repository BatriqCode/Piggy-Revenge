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

public class Bird {
    private Body body;
    private Texture texture;
    private float radius;
    private Vector2 visualPosition;
    private float health;
    private boolean destroyed;

    public Bird(PhysicsWorld physicsWorld, float x, float y, float radius) {
        this.radius = radius;
        this.body = physicsWorld.createPigBody(x, y, radius);
        this.body.setUserData(this);
        this.visualPosition = new Vector2(x, y);
        this.health = radius * 1.8f;

        // Create a bird texture so targets appear as birds
        final int r = (int) radius;
        final String key = "bird:" + r;
        this.texture = TextureCache.get(key, () -> {
            Pixmap pixmap = new Pixmap(r * 2 + 2, r * 2 + 2, Pixmap.Format.RGBA8888);
            pixmap.setColor(new Color(0.86f, 0.08f, 0.05f, 1f));
            pixmap.fillCircle(r + 1, r + 1, r);
            pixmap.setColor(new Color(1f, 0.82f, 0.18f, 1f));
            pixmap.fillTriangle((int)(r * 1.6f), (int)(r + 1), (int)(r * 2.2f), (int)(r * 0.8f), (int)(r * 2.2f), (int)(r * 1.2f));
            pixmap.setColor(Color.WHITE);
            pixmap.fillCircle((int)(r * 0.78f), (int)(r * 1.35f), Math.max(2, (int)(r * 0.18f)));
            pixmap.setColor(Color.BLACK);
            pixmap.fillCircle((int)(r * 0.84f), (int)(r * 1.35f), Math.max(1, (int)(r * 0.08f)));
            pixmap.setColor(Color.BLACK);
            pixmap.drawCircle(r + 1, r + 1, r);
            Texture t = new Texture(pixmap);
            pixmap.dispose();
            return t;
        });
    }

    public void update() {
        visualPosition.set(body.getPosition().x * PhysicsWorld.PPM, body.getPosition().y * PhysicsWorld.PPM);
    }

    public void draw(SpriteBatch batch) {
        if (destroyed) return;
        float x = visualPosition.x - radius;
        float y = visualPosition.y - radius;
        float rotation = body.getAngle() * MathUtils.radiansToDegrees;

        batch.draw(texture, x, y, radius, radius, radius * 2, radius * 2, 1, 1, rotation, 0, 0, texture.getWidth(), texture.getHeight(), false, false);
    }

    public Body getBody() {
        return body;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public void damage(float amount) {
        if (destroyed) return;
        health -= amount;
        if (health <= 0f) {
            destroyed = true;
        }
    }

    public void dispose() {
        // Texture is cached; do not dispose per instance
    }
}
