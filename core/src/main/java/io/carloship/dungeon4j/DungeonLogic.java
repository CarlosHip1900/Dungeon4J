package io.carloship.dungeon4j;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Random;

public class DungeonLogic {

    private static final Random RANDOM = new Random();
    private static final int MAX_ATTEMPTS = 200;
    private static final int ROOM_PADDING = 8;

    private final int roomIndex;
    private final int minRoomSize;
    private final int maxRoomSize;

    private final Array<Room> roomArray;
    private final Array<Gate> gateArray;
    private final Array<Door> doorArray;

    public DungeonLogic(int roomIndex, int minRoomSize, int maxRoomSize) {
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

        for (int i = 0; i < roomIndex; i++) {
            for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
                int s2d = RANDOM.nextInt(minRoomSize, maxRoomSize);

                if (sw <= s2d || sh <= s2d) continue;
                int rx = RANDOM.nextInt(0, sw - s2d);
                int ry = RANDOM.nextInt(0, sh - s2d);

                Rectangle cb = new Rectangle(rx, ry, s2d, s2d);

                if (!overlaps(cb)) {
                    Color color = new Color(RANDOM.nextFloat(), RANDOM.nextFloat(), RANDOM.nextFloat(), 1f);
                    roomArray.add(new Room(s2d, rx, ry, color, cb));
                    break;
                }
            }
        }

        connectNeighborRooms();
    }

    private boolean overlaps(Rectangle rectangle) {
        Rectangle padded = new Rectangle(
            rectangle.x - ROOM_PADDING,
            rectangle.y - ROOM_PADDING,
            rectangle.width + ROOM_PADDING * 2,
            rectangle.height + ROOM_PADDING * 2
        );

        for (Room room : roomArray) {
            if (room.getBounds().overlaps(padded)) return true;
        }
        return false;
    }

    private void connectNeighborRooms() {
        if (roomArray.size < 2) return;

        Array<Room> connected = new Array<>();
        Array<Room> unconnected = new Array<>(roomArray);

        connected.add(unconnected.pop());

        while (unconnected.size > 0) {
            Room bestFrom = null;
            Room bestTo = null;
            float shortestDist = Float.MAX_VALUE;

            for (Room from : connected) {
                Vector2 c1 = from.getCenter();
                for (Room to : unconnected) {
                    float dist = c1.dst(to.getCenter());
                    if (dist < shortestDist) {
                        shortestDist = dist;
                        bestFrom = from;
                        bestTo = to;
                    }
                }
            }

            if (bestFrom != null) {
                createGateAndDoors(bestFrom, bestTo);
                connected.add(bestTo);
                unconnected.removeValue(bestTo, true);
            }
        }
    }

    public enum Side {
        LEFT, RIGHT, TOP, BOTTOM
    }

    private void createGateAndDoors(Room a, Room b) {
        Vector2 start = a.getCenter();
        Vector2 end = b.getCenter();
        Vector2 corner = new Vector2(end.x, start.y);

        gateArray.add(new Gate(a, b, start, corner, end));

        Side sideA;
        Side sideB;

        if (Math.abs(end.x - start.x) < 0.01f) {
            sideA = (end.y >= start.y) ? Side.TOP : Side.BOTTOM;
            sideB = (sideA == Side.TOP) ? Side.BOTTOM : Side.TOP;
        } else if (Math.abs(end.y - start.y) < 0.01f) {
            sideA = (end.x >= start.x) ? Side.RIGHT : Side.LEFT;
            sideB = (sideA == Side.RIGHT) ? Side.LEFT : Side.RIGHT;
        } else {
            sideA = (corner.x >= start.x) ? Side.RIGHT : Side.LEFT;
            sideB = (end.y >= corner.y) ? Side.BOTTOM : Side.TOP;
        }

        doorArray.add(createDoorOnSide(a, sideA, corner));
        doorArray.add(createDoorOnSide(b, sideB, corner));
    }

    private Door createDoorOnSide(Room room, Side side, Vector2 corridorRef) {
        float half = room.getSize() / 2f;
        Vector2 center = room.getCenter();
        float margin = 8f;

        return switch (side) {
            case LEFT -> {
                float y = clamp(corridorRef.y, room.getStartY() + margin, room.getStartY() + room.getSize() - margin);
                yield new Door(center.x - half, y);
            }
            case RIGHT -> {
                float y = clamp(corridorRef.y, room.getStartY() + margin, room.getStartY() + room.getSize() - margin);
                yield new Door(center.x + half, y);
            }
            case BOTTOM -> {
                float x = clamp(corridorRef.x, room.getStartX() + margin, room.getStartX() + room.getSize() - margin);
                yield new Door(x, center.y - half);
            }
            default -> {
                float x = clamp(corridorRef.x, room.getStartX() + margin, room.getStartX() + room.getSize() - margin);
                yield new Door(x, center.y + half);
            }
        };
    }

    private float clamp(float val, float min, float max) {
        if (min > max) return (min + max) / 2f;
        return Math.clamp(max, min, val);
    }

    public void render(ShapeRenderer sr) {
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(Color.LIGHT_GRAY);
        for (Gate gate : gateArray) {
            sr.line(gate.start, gate.corner);
            sr.line(gate.corner, gate.end);
        }
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (Room room : roomArray) {
            sr.setColor(room.getColor());
            sr.rect(room.getStartX(), room.getStartY(), room.getSize(), room.getSize());
        }

        sr.setColor(Color.BLACK);
        float doorSize = 8f;
        var dcv = doorSize / 2f;
        for (Door door : doorArray) {
            var x = door.x - dcv;
            var y = door.y - dcv;
            sr.rect(x, y, doorSize, doorSize);
        }

        sr.end();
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
