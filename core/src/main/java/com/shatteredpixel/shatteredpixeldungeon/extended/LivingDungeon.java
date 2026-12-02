// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.extended;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DungeonHunter;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.plants.*;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;

public final class LivingDungeon {
    private LivingDungeon(){}
    public static void generate(Level l){
        if(!SPDSettings.extendedEvents() || !(l instanceof RegularLevel) || Dungeon.branch!=0 || Dungeon.depth<2 || Dungeon.depth>=25 || Dungeon.bossLevel())return;
        if(Dungeon.daily || Dungeon.dailyReplay)return;
        java.util.Random rng=new java.util.Random(Dungeon.seedCurDepth()^0x45A7F24B8C13L);
        if(rng.nextInt(100)>=15)return;
        place(l,DungeonEvents.choose(Dungeon.depth,rng),rng,false);
    }
    public static boolean force(Level l,int variant){
        if(!DevTools.ready()||!(l instanceof RegularLevel)||Dungeon.branch!=0||Dungeon.bossLevel()
            ||l.extendedEvent==1||l.extendedEvent==2||l.extendedEvent==4||!DungeonEvents.valid(variant))return false;
        return place(l,variant,new java.util.Random(),true);
    }
    private static boolean place(Level l,int variant,java.util.Random rng,boolean live){
        int kind=DungeonEvents.QUEST[variant];
        // Restrict both clues and boss to ordinary reachable floor tiles, never locked rooms.
        boolean[] reachable=new boolean[l.length()];
        java.util.ArrayDeque<Integer> queue=new java.util.ArrayDeque<>();
        queue.add(l.entrance());reachable[l.entrance()]=true;
        int[] dx={-1,1,0,0},dy={0,0,-1,1};
        while(!queue.isEmpty()){
            int pos=queue.removeFirst(),x=pos%l.width(),y=pos/l.width();
            for(int j=0;j<4;j++){
                int nx=x+dx[j],ny=y+dy[j];if(nx<0||ny<0||nx>=l.width()||ny>=l.height())continue;
                int next=nx+ny*l.width();
                if(!reachable[next]&&l.passable[next]&&!l.pit[next]&&!l.avoid[next]){
                    reachable[next]=true;queue.add(next);
                }
            }
        }
        java.util.ArrayList<Integer> cells=new java.util.ArrayList<>();
        for(int i=0;i<l.length();i++){
            if(reachable[i]&&l.passable[i]&&!l.solid[i]&&!l.avoid[i]&&!l.pit[i]&&!FloorHints.door(l.map[i])&&l.findMob(i)==null
              &&l.heaps.get(i)==null&&l.traps.get(i)==null&&l.distance(i,l.entrance())>=4&&i!=l.exit()
              &&((RegularLevel)l).room(i) instanceof StandardRoom)cells.add(i);
        }
        if(live)cells.removeIf(i->i==Dungeon.hero.pos||com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(i)!=null);
        if(cells.size()<=DungeonEvents.needed(kind))return false;
        java.util.Collections.shuffle(cells,rng);
        int boss=-1;
        for(int i:cells)if(l.distance(i,l.entrance())>=8){boss=i;break;}
        if(boss<0)return false;
        cells.remove(Integer.valueOf(boss));
        DungeonHunter h=new DungeonHunter();
        h.configure(Dungeon.depth,variant);h.pos=boss;
        int[] clues=new int[DungeonEvents.needed(kind)];
        // Prefer clues on the route near the entrance, then further from the first clue.
        cells.sort((a,b)->Integer.compare(l.distance(a,l.entrance()),l.distance(b,l.entrance())));
        clues[0]=cells.get(0);
        if(clues.length>1){
            int far=clues[0];
            for(int c:cells)if(l.distance(c,clues[0])>l.distance(far,clues[0]))far=c;
            if(far==clues[0])return false;
            clues[1]=far;
        }
        if(live)com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(h);else l.mobs.add(h);
        l.extendedEvent=1;l.extendedVariant=variant;
        l.extendedClues=clues;l.extendedClueMask=0;l.extendedDuelHit=false;
        return true;
    }
    public static boolean active(Level l){return l!=null&&(l.extendedEvent==1||l.extendedEvent==2);}
    public static boolean dark(Level l){return active(l)&&l.extendedVariant==13;}
    public static void observe(Level l){
        if(l==null||Dungeon.hero==null||!Dungeon.hero.isAlive()||!DungeonEvents.valid(l.extendedVariant)
            ||l.extendedEvent<1||l.extendedEvent==3||l.extendedEvent==5)return;
        int kind=DungeonEvents.QUEST[l.extendedVariant];
        if(l.extendedClues==null||l.extendedClues.length!=DungeonEvents.needed(kind))return;
        int oldMask=l.extendedClueMask;
        for(int i=0;i<l.extendedClues.length;i++){
            int cell=l.extendedClues[i];
            if(cell<0||cell>=l.length()||(l.extendedClueMask&(1<<i))!=0)continue;
            // Physical clues: approach and step onto the tile; no coordinates in the journal.
            boolean near=DungeonEvents.TOUCH[kind]?l.heroFOV[cell]&&l.distance(Dungeon.hero.pos,cell)<=1:
                l.heroFOV[cell]&&l.distance(Dungeon.hero.pos,cell)<=3;
            if(near){
                l.extendedClueMask|=1<<i;
                GLog.i(DungeonEvents.clue(kind,i));
                if(l.extendedEvent==1)l.extendedEvent=2;
            }
        }
        if(l.extendedEvent==4&&DungeonEvents.allClues(kind,l.extendedClueMask)){
            boolean returned=!DungeonEvents.RETURN[kind]||
                (oldMask==l.extendedClueMask&&l.heroFOV[l.extendedClues[0]]&&l.distance(Dungeon.hero.pos,l.extendedClues[0])<=1);
            if(returned){
                l.extendedEvent=3;GLog.p("Скрытое задание выполнено: "+DungeonEvents.QUESTS[kind]);
            }
        }
    }
    public static void victory(DungeonHunter hunter){
        Level l=Dungeon.level;
        if(!active(l))return;
        if(!DungeonEvents.valid(l.extendedVariant)){
            l.extendedEvent=3;GLog.p("Задание выполнено: охотник повержен.");return;
        }
        int kind=DungeonEvents.QUEST[l.extendedVariant];
        l.extendedEvent=DungeonEvents.victory(kind,l.extendedClueMask,l.extendedDuelHit);
        GLog.p("Угроза устранена: "+hunter.name());
        if(l.extendedEvent==3)GLog.p("Скрытое задание выполнено: "+DungeonEvents.QUESTS[kind]);
        else if(l.extendedEvent==4)GLog.i("Остались незавершённые условия задания. Проверьте журнал.");
        else GLog.w("Условие поединка не выполнено. Добыча мини-босса сохранена.");
    }
    public static void reward(Mob m){
        if(Dungeon.level==null || Dungeon.hero==null || Dungeon.daily || Dungeon.dailyReplay)return;
        if(m.extendedRewardPaid || m.alignment!=Char.Alignment.ENEMY)return;
        boolean mini=Char.hasProp(m,Char.Property.MINIBOSS) && !Char.hasProp(m,Char.Property.BOSS);
        boolean champ=!m.buffs(ChampionEnemy.class).isEmpty();
        if(!mini&&!champ)return;
        if(m.extendedRespawned)return; // only original enemies and one-time minibosses
        if(!SPDSettings.extendedRewards() && !(m instanceof DungeonHunter))return;
        m.extendedRewardPaid=true;
        // One guaranteed extra item. Explicit allowlist avoids progression items,
        // healing, high-tier equipment, and exotic conversions.
        Dungeon.level.drop(rewardItem(mini),m.pos).sprite.drop();
    }
    private static Item rewardItem(boolean mini){
        int roll=Random.Int(100);
        if(mini){
            if(roll<35){
                switch(Random.Int(3)){
                    case 0:return new PotionOfFrost();
                    case 1:return new PotionOfPurity();
                    default:return new PotionOfToxicGas();
                }
            }
            if(roll<60){
                switch(Random.Int(3)){
                    case 0:return new ScrollOfMirrorImage();
                    case 1:return new ScrollOfTerror();
                    default:return new ScrollOfRage();
                }
            }
            if(roll<85)return rewardStone();
            return new ThrowingStone().quantity(2);
        }
        if(roll<45){
            switch(Random.Int(4)){
                case 0:return new Icecap.Seed();
                case 1:return new Firebloom.Seed();
                case 2:return new Blindweed.Seed();
                default:return new Stormvine.Seed();
            }
        }
        if(roll<85)return rewardStone();
        return new ThrowingStone().quantity(1);
    }
    private static Item rewardStone(){
        switch(Random.Int(3)){
            case 0:return new StoneOfFlock();
            case 1:return new StoneOfShock();
            default:return new StoneOfFear();
        }
    }
    public static String quest(int depth){
        int state=0,variant=-1,mask=0;
        try{
            if(depth==Dungeon.depth&&Dungeon.branch==0&&Dungeon.level!=null){
                state=Dungeon.level.extendedEvent;variant=Dungeon.level.extendedVariant;mask=Dungeon.level.extendedClueMask;
            }else if(Dungeon.levelHasBeenGenerated(depth,0)){
                Bundle l=FileUtils.bundleFromFile(GamesInProgress.depthFile(GamesInProgress.curSlot,depth,0)).getBundle("level");
                state=l.getInt("extended_event");variant=l.contains("extended_variant")?l.getInt("extended_variant"):-1;
                mask=l.getInt("extended_clue_mask");
            }
        }catch(Exception ignored){return "";}
        if(state==0)return "";
        if(!DungeonEvents.valid(variant)){
            if(state==1)return "Странные следы: исследуйте этаж.";
            if(state==2)return "Скрытое задание: победить охотника.";
            return "Задание: охотник повержен.";
        }
        int kind=DungeonEvents.QUEST[variant];
        if(state==1)return DungeonEvents.RUMORS[variant]+"\nИсследуйте обычные комнаты: "+(DungeonEvents.TOUCH[kind]?"осмотрите комнаты вблизи, подходя к подозрительным местам.":"осмотрите окрестности.");
        String title=DungeonEvents.EVENTS[DungeonEvents.EVENT[variant]]+" / "+DungeonEvents.QUESTS[kind];
        if(state==3)return title+"\nВыполнено. "+DungeonEvents.BOSSES[variant]+" повержен.";
        if(state==5)return title+"\nУгроза устранена, но условие ближнего боя не выполнено.";
        int clues=Integer.bitCount(mask&((1<<DungeonEvents.needed(kind))-1));
        String text=title+"\nСледы: "+clues+"/"+DungeonEvents.needed(kind);
        if(state==2)text+="\nПобедите: "+DungeonEvents.BOSSES[variant]+(kind==6?" (хотя бы один удар в ближнем бою).":".");
        else text+="\nПротивник повержен. "+(DungeonEvents.RETURN[kind]?"Найдите все следы и вернитесь к первому.":"Найдите оставшиеся следы.");
        return text;
    }
}
