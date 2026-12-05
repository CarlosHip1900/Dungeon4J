package io.carloship.dungeon4j;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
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

            if (bestFrom != null && bestTo != null) {
                createGateAndDoors(bestFrom, bestTo);
                connected.add(bestTo);
                unconnected.removeValue(bestTo, true);
            }
        }
    }

    private void createGateAndDoors(Room a, Room b) {
        Vector2 start = a.getCenter();
        Vector2 end = b.getCenter();
        Vector2 corner = new Vector2(end.x, start.y);

        gateArray.add(new Gate(a, b, start, corner, end));

        doorArray.add(calculateEdgeDoor(a, corner));
        doorArray.add(calculateEdgeDoor(b, corner));
    }

    private Door calculateEdgeDoor(Room room, Vector2 target) {
        Vector2 center = room.getCenter();
        float half = room.getSize() / 2f;
        float dx = target.x - center.x;
        float dy = target.y - center.y;

        if (Math.abs(dx) > Math.abs(dy)) {
            float doorX = center.x + Math.signum(dx) * half;
            return new Door(room, doorX, center.y);
        } else {
            float doorY = center.y + Math.signum(dy) * half;
            return new Door(room, center.x, doorY);
        }
    }

    public void render(SpriteBatch batch, ShapeRenderer sr) {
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

        sr.setColor(Color.YELLOW);
        float doorSize = 4f;
        for (Door door : doorArray) {
            sr.rect(door.x - doorSize / 2f, door.y - doorSize / 2f, doorSize, doorSize);
        }
        sr.end();
    }

    @Getter
    @AllArgsConstructor
    public class Room {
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
    public class Gate {
        private Room from;
        private Room to;
        private Vector2 start;
        private Vector2 corner;
        private Vector2 end;
    }

    @Getter
    @AllArgsConstructor
    public class Door {
        private Room room;
        private float x;
        private float y;
    }
}
