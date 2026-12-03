// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.extended;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

public final class FloorHints {
    private FloorHints(){}
    public static boolean door(int t){
        return t==Terrain.DOOR || t==Terrain.OPEN_DOOR || t==Terrain.SECRET_DOOR ||
            t==Terrain.LOCKED_DOOR || t==Terrain.CRYSTAL_DOOR || t==Terrain.HERO_LKD_DR;
    }
    public static boolean locked(int t){
        return t==Terrain.LOCKED_DOOR || t==Terrain.CRYSTAL_DOOR || t==Terrain.HERO_LKD_DR;
    }
    public static boolean missingDoor(int[] map,boolean[] opened,boolean[] visited){
        for(int i=0;i<map.length;i++){
            int t=map[i];
            // Crystal-key doors are optional and must not keep a floor marked incomplete.
            if(t==Terrain.CRYSTAL_DOOR) continue;
            if(t==Terrain.SECRET_DOOR || locked(t)) return true;
            if(t==Terrain.DOOR || t==Terrain.OPEN_DOOR){
                if(opened!=null && opened.length==map.length){
                    if(!opened[i])return true;
                }else if(t==Terrain.DOOR && (visited==null || visited.length!=map.length || !visited[i]))return true;
            }
        }
        return false;
    }
    public static boolean hidden(Level l){
        for(Heap h:l.heaps.valueList())if(h.hidden && !h.items.isEmpty())return true;
        return false;
    }
    public static String suffix(int depth){
        if(!SPDSettings.extendedInterface())return "";
        boolean doors=false,loot=false;
        try{
            if(Dungeon.branch==0 && depth==Dungeon.depth && Dungeon.level!=null){
                Level l=Dungeon.level;
                doors=missingDoor(l.map,l.extendedOpenedDoors,l.visited);
                loot=hidden(l);
            }else if(Dungeon.levelHasBeenGenerated(depth,0)){
                Bundle l=FileUtils.bundleFromFile(GamesInProgress.depthFile(GamesInProgress.curSlot,depth,0)).getBundle("level");
                doors=missingDoor(l.getIntArray("map"),l.contains("extended_opened_doors")?l.getBooleanArray("extended_opened_doors"):null,l.getBooleanArray("visited"));
                for(Bundle h:l.getBundleArray("heaps"))if(h.getBoolean("hidden")){loot=true;break;}
            }
        }catch(Exception e){return "";}
        return (doors?" *":"")+(loot?" * *":"");
    }
}
