package com.angrybirds.graphics;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ObjectMap;
import java.util.function.Supplier;

public final class TextureCache {
    private static final ObjectMap<String, Texture> cache = new ObjectMap<>();

    private TextureCache() {}

    public static Texture get(String key, Supplier<Texture> creator) {
        if (!cache.containsKey(key)) {
            cache.put(key, creator.get());
        }
        return cache.get(key);
    }

    public static void disposeAll() {
        for (Texture t : cache.values()) {
            if (t != null) t.dispose();
        }
        cache.clear();
    }
}

