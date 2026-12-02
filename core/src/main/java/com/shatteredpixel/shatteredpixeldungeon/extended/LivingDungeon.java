// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.extended;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DungeonHunter;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.watabou.utils.FileUtils;

public final class LivingDungeon {
    private LivingDungeon(){}
    public static void generate(Level l){
        if(!SPDSettings.extendedEvents() || !(l instanceof RegularLevel) || Dungeon.branch!=0 || Dungeon.depth<2 || Dungeon.depth>=25 || Dungeon.bossLevel())return;
        if(Dungeon.daily || Dungeon.dailyReplay)return;
        java.util.Random rng=new java.util.Random(Dungeon.seedCurDepth()^0x45A7F24B8C13L);
        if(rng.nextInt(100)>=15)return;
        java.util.ArrayList<Integer> cells=new java.util.ArrayList<>();
        for(int i=0;i<l.length();i++){
            if(l.passable[i]&&!l.solid[i]&&!l.avoid[i]&&!l.pit[i]&&!FloorHints.door(l.map[i])&&l.findMob(i)==null
              &&l.heaps.get(i)==null&&l.traps.get(i)==null&&l.distance(i,l.entrance())>=8&&i!=l.exit())cells.add(i);
        }
        if(cells.isEmpty())return;
        DungeonHunter h=new DungeonHunter();
        h.configure(Dungeon.depth);
        h.pos=cells.get(rng.nextInt(cells.size()));
        l.mobs.add(h);l.extendedEvent=1;
    }
    public static void reward(Mob m){
        if(Dungeon.level==null || Dungeon.hero==null || Dungeon.daily || Dungeon.dailyReplay)return;
        if(m.extendedRewardPaid || m.alignment!=Char.Alignment.ENEMY)return;
        boolean mini=Char.hasProp(m,Char.Property.MINIBOSS) && !Char.hasProp(m,Char.Property.BOSS);
        boolean champ=!m.buffs(ChampionEnemy.class).isEmpty();
        if(!mini&&!champ)return;
        if(!SPDSettings.extendedRewards() && !(m instanceof DungeonHunter))return;
        m.extendedRewardPaid=true;
        // A tiny guaranteed reward, not affected by wealth rings; no progression items.
        int depth=Math.max(1,Dungeon.depth);
        int amount=mini?8+depth:3+depth/3;
        Dungeon.level.drop(new Gold(amount),m.pos).sprite.drop();
    }
    public static String quest(int depth){
        int state=0;
        try{
            if(depth==Dungeon.depth&&Dungeon.branch==0)state=Dungeon.level.extendedEvent;
            else if(Dungeon.levelHasBeenGenerated(depth,0))
                state=FileUtils.bundleFromFile(GamesInProgress.depthFile(GamesInProgress.curSlot,depth,0)).getBundle("level").getInt("extended_event");
        }catch(Exception ignored){}
        switch(state){
            case 1:return "Странные следы: исследуйте этаж.";
            case 2:return "Скрытое задание: победить охотника.";
            case 3:return "Задание: охотник повержен.";
            default:return "";
        }
    }
}
