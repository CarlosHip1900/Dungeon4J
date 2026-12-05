package io.carloship.dungeon4j;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

public class Dungeon4J extends ApplicationAdapter {

    public static final Color BACKGROUND_COLOR = new Color(0.15f, 0.15f, 0.2f, 1f);

    private SpriteBatch batch;
    private DungeonLogic dungeonLogic;
    private ShapeRenderer shapeRenderer;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        dungeonLogic = new DungeonLogic(100, 1, 200);
        dungeonLogic.create();
    }

    @Override
    public void render() {
        ScreenUtils.clear(BACKGROUND_COLOR);
        batch.begin();
        dungeonLogic.render(batch, shapeRenderer);
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
    }
}
