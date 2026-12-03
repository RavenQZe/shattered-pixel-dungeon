// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.extended;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

/** Map coverage, independent of doors opened, loot and the vanilla exploration score. */
public final class FloorExploration {
    private FloorExploration() {}

    private static boolean requiredTile(int t) {
        if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.CHASM) return false;
        if (t < 0 || t >= Terrain.flags.length) return false;
        return (Terrain.flags[t] & (Terrain.PASSABLE | Terrain.AVOID)) != 0;
    }

    private static boolean connectedTile(int t) {
        // Treat ordinary doors and destructible barriers as future paths, but
        // never require areas accessible only through a closed crystal-key door.
        return requiredTile(t) || t == Terrain.DOOR || t == Terrain.OPEN_DOOR
                || t == Terrain.LOCKED_DOOR || t == Terrain.HERO_LKD_DR
                || t == Terrain.SECRET_DOOR || t == Terrain.BARRICADE
                || t == Terrain.BOOKSHELF || t == Terrain.LOCKED_EXIT;
    }

    public static boolean incomplete(int[] map, int width, boolean[] visited) {
        if (map == null || visited == null || width <= 0 || map.length == 0
                || map.length % width != 0 || visited.length != map.length) return false;
        boolean[] reached = new boolean[map.length];
        int[] queue = new int[map.length];
        int head = 0, tail = 0;
        for (int i = 0; i < map.length; i++) {
            if (map[i] == Terrain.ENTRANCE || map[i] == Terrain.ENTRANCE_SP) {
                reached[i] = true;
                queue[tail++] = i;
            }
        }
        // Some special levels do not have a conventional entrance tile.
        if (tail == 0) {
            for (int i = 0; i < map.length; i++) {
                if (visited[i] && requiredTile(map[i])) {
                    reached[i] = true;
                    queue[tail++] = i;
                    break;
                }
            }
        }
        if (tail == 0) return false;
        while (head < tail) {
            int cell = queue[head++];
            if (requiredTile(map[cell]) && !visited[cell]) return true;
            if (cell % width != 0) tail = enqueue(map, reached, queue, tail, cell - 1);
            if (cell % width != width - 1) tail = enqueue(map, reached, queue, tail, cell + 1);
            if (cell >= width) tail = enqueue(map, reached, queue, tail, cell - width);
            if (cell < map.length - width) tail = enqueue(map, reached, queue, tail, cell + width);
        }
        return false;
    }

    private static int enqueue(int[] map, boolean[] reached, int[] queue, int tail, int cell) {
        if (!reached[cell] && connectedTile(map[cell])) {
            reached[cell] = true;
            queue[tail++] = cell;
        }
        return tail;
    }
}
