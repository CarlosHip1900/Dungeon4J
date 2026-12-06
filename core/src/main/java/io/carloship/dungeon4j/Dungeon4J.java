package io.carloship.dungeon4j;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

public class Dungeon4J extends ApplicationAdapter {

    public static final Color BACKGROUND_COLOR = new Color(0.15f, 0.15f, 0.2f, 1f);

    private DungeonLogic_V1 dungeonLogic;
    private ShapeRenderer shapeRenderer;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        dungeonLogic = new DungeonLogic_V1(25, 50, 200);
        dungeonLogic.create();
    }

    @Override
    public void render() {
        ScreenUtils.clear(BACKGROUND_COLOR);
        dungeonLogic.render(shapeRenderer);
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }
}
