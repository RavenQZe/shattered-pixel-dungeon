// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class DungeonHunter extends Mob {
    private int tier=1;
    {
        spriteClass=GnollSprite.class;
        properties.add(Property.MINIBOSS);
        state=WANDERING;
        lootChance=0;
    }
    public void configure(int depth){
        tier=Math.max(1,Math.min(5,(depth-1)/5+1));
        HP=HT=18+12*tier;
        defenseSkill=3+3*tier;
        EXP=2+tier;
        maxLvl=5*tier+4;
    }
    @Override public String name(){return "охотник подземелья";}
    @Override public String description(){return "Опасный бродячий противник. Он оставил странные следы на этом этаже. Победа завершит скрытое задание.";}
    @Override public int damageRoll(){return Random.NormalIntRange(2+2*tier,6+3*tier);}
    @Override public int attackSkill(Char target){return 9+4*tier;}
    @Override public int drRoll(){return super.drRoll()+Random.NormalIntRange(0,tier);}
    @Override public void notice(){
        super.notice();
        if(Dungeon.level.extendedEvent==1){
            Dungeon.level.extendedEvent=2;
            GLog.w("Следы охотника! Скрытое задание: победить охотника подземелья.");
        }
    }
    @Override public void die(Object cause){
        if(Dungeon.level.extendedEvent==1||Dungeon.level.extendedEvent==2){
            Dungeon.level.extendedEvent=3;
            GLog.p("Задание выполнено: охотник повержен.");
        }
        super.die(cause);
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("extended_hunter_tier",tier);}
    @Override public void restoreFromBundle(Bundle b){
        super.restoreFromBundle(b);
        tier=Math.max(1,Math.min(5,b.getInt("extended_hunter_tier")));
        defenseSkill=3+3*tier;EXP=2+tier;
    }
}
