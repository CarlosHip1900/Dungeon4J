package io.carloship.dungeon4j;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import lombok.AllArgsConstructor;
import lombok.Getter;

public class DungeonLogic_V2 {

    private final int roomIndex;
    private final int minRoomSize;
    private final int maxRoomSize;

    private final Array<Room> roomArray;
    private final Array<Gate> gateArray;
    private final Array<Door> doorArray;

    public DungeonLogic_V2(int roomIndex, int minRoomSize, int maxRoomSize) {
        this.roomIndex = roomIndex;
        this.minRoomSize = minRoomSize;
        this.maxRoomSize = maxRoomSize;
        this.roomArray = new Array<>();
        this.gateArray = new Array<>();
        this.doorArray = new Array<>();
    }

    public void create() {
        roomArray.clear();
        gateArray.clear();
        doorArray.clear();

        int sw = Gdx.graphics.getWidth();
        int sh = Gdx.graphics.getHeight();

    }

    @Getter
    @AllArgsConstructor
    public static class Room {
        private int size;
        private int startX, startY;
        private Color color;
        private Rectangle bounds;

        public Vector2 getCenter() {
            return new Vector2(startX + size / 2f, startY + size / 2f);
        }
    }

    @Getter
    @AllArgsConstructor
    public static class Gate {
        private Room from;
        private Room to;
        private Vector2 start;
        private Vector2 corner;
        private Vector2 end;
    }

    @Getter
    @AllArgsConstructor
    public static class Door {
        private float x;
        private float y;
    }
}
