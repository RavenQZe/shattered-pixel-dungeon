package com.shatteredpixel.shatteredpixeldungeon.extended;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFlock;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CrackedSpyglass;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
public final class DevTools {
    private DevTools(){}
    public static final String SEED="EXTENDED-TEST";
    public static boolean testRun(){return SEED.equals(Dungeon.customSeedText)&&!Dungeon.daily&&!Dungeon.dailyReplay;}
    public static boolean ready(){return testRun()&&Dungeon.hero!=null&&Dungeon.hero.isAlive()&&Dungeon.hero.ready&&Dungeon.level!=null;}
    private static int cell(boolean door){
        Level l=Dungeon.level;
        int best=-1,dist=Integer.MAX_VALUE;
        for(int i=0;i<l.length();i++){
            int d=l.distance(i,Dungeon.hero.pos);
            if(d<1||d>8||!l.heroFOV[i]||l.findMob(i)!=null||Actor.findChar(i)!=null||l.heaps.get(i)!=null||l.traps.get(i)!=null||l.pit[i]||l.avoid[i])continue;
            if(door?l.map[i]!=Terrain.DOOR:(!l.passable[i]||l.solid[i]||FloorHints.door(l.map[i])||i==l.exit()||i==l.entrance()))continue;
            if(d<dist){best=i;dist=d;}
        }
        return best;
    }
    public static String boss(int variant,boolean chain){
        if(!ready()||!DungeonEvents.valid(variant))return "Дождитесь хода героя.";
        if(chain)return LivingDungeon.force(Dungeon.level,variant)?"Событие создано. Проверьте журнал.":"Не удалось создать событие: активное задание или неподходящий этаж.";
        int pos=cell(false);
        if(pos<0)return "Нет свободной клетки в поле зрения.";
        DungeonHunter h=new DungeonHunter();h.configure(Dungeon.depth,variant);h.pos=pos;
        h.extendedStandalone=true;GameScene.add(h);
        return "Появился: "+h.name();
    }
    public static String champion(){
        if(!ready())return "Дождитесь хода героя.";
        if(!(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel))return "Перейдите на обычный этаж.";
        int pos=cell(false);if(pos<0)return "Нет свободной клетки в поле зрения.";
        Mob m=Dungeon.level.createMob();if(m==null)return "На этом этаже нет обычных противников.";
        m.pos=pos;m.state=m.WANDERING;Buff.affect(m,ChampionEnemy.Blessed.class);
        GameScene.add(m);return "Чемпион создан.";
    }
    public static String mimic(){
        if(!ready())return "Дождитесь хода героя.";
        int pos=cell(true);if(pos<0)return "Подойдите к свободной закрытой двери.";
        GameScene.add(Mimic.spawnAt(pos,EbonyMimic.class,false));
        return "Дверной мимик создан.";
    }
    public static String hidden(){
        if(!ready())return "Дождитесь хода героя.";
        int pos=cell(false);if(pos<0)return "Нет свободной клетки в поле зрения.";
        Dungeon.level.drop(new StoneOfFlock(),pos).hidden=true;
        return "Скрытый предмет создан. Проверьте журнал.";
    }
    public static String trinket(boolean mimic){
        if(!ready())return "Дождитесь хода героя.";
        Item item=mimic?new MimicTooth():new CrackedSpyglass();
        Dungeon.level.drop(item.identify(),Dungeon.hero.pos).sprite.drop();
        return "Безделушка лежит под героем.";
    }
}
