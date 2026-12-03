import com.shatteredpixel.shatteredpixeldungeon.extended.FloorExploration;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.util.Arrays;

public final class FloorExplorationTest {
    private static int checks;
    private static void check(boolean expected, int[] map, int width, boolean[] visited, String name) {
        checks++;
        if (FloorExploration.incomplete(map, width, visited) != expected)
            throw new AssertionError(name);
    }
    private static boolean[] seen(int length, int... cells) {
        boolean[] out = new boolean[length];
        for (int i : cells) out[i] = true;
        return out;
    }
    public static void main(String[] args) {
        int W = Terrain.WALL, E = Terrain.ENTRANCE, F = Terrain.EMPTY, D = Terrain.DOOR;
        int C = Terrain.CRYSTAL_DOOR, S = Terrain.SECRET_DOOR, L = Terrain.LOCKED_DOOR;
        int[] a = {W,W,W,W,W, W,E,D,F,W, W,W,W,W,W};
        check(true,a,5,seen(15,6,7),"unseen room");
        check(false,a,5,seen(15,6,8),"unopened visible route, all floor explored");
        a[7] = C;
        check(false,a,5,seen(15,6),"optional blue-key room excluded");
        a[7] = S;
        check(true,a,5,seen(15,6,7),"hidden room counts");
        a[7] = L;
        check(true,a,5,seen(15,6,7),"ordinary locked route counts");
        check(false,a,5,seen(15,6,8),"ordinary door alone does not count");
        a[7] = Terrain.OPEN_DOOR;
        check(true,a,5,seen(15,6,7),"open door does not imply explored");
        a[7] = Terrain.BARRICADE;
        check(true,a,5,seen(15,6,7),"room behind barricade");
        a[7] = Terrain.CHASM;
        check(false,a,5,seen(15,6),"unreachable floor behind chasm");
        int[] b={W,W,W,W,W,W, W,E,C,F,F,W, W,F,F,F,W,W, W,W,W,W,W,W};
        check(true,b,6,seen(24,7,13,14,15,9),"optional door with other route remains explorable");
        check(false,b,6,seen(24,7,13,14,15,9,10),"all reachable cells visible");
        int[] c={W,W,W,W,W,W,W,W,W,W,W,W,W,F,F,W,W,W,W,W};
        check(true,c,5,seen(20,13),"special floor without entrance");
        check(false,c,5,seen(20,13,14),"special floor completed");
        check(false,c,0,seen(20,13),"invalid width");
        check(false,c,5,new boolean[0],"invalid saved coverage");
        System.out.println("Floor exploration: "+checks+" checks passed");
    }
}
