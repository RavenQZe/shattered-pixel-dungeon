// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.extended.DungeonEvents;
import com.shatteredpixel.shatteredpixeldungeon.extended.LivingDungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class DungeonHunter extends Mob {
    private int tier=1,variant=-1,turns,hits,parries;
    private boolean phase,summoned,charge;
    public boolean extendedStandalone;
    {
        spriteClass=GnollSprite.class;
        properties.add(Property.MINIBOSS);
        state=WANDERING;
        lootChance=0;
    }
    public void configure(int depth,int variant){
        this.variant=variant;
        tier=DungeonEvents.region(depth)+1;
        HP=HT=18+12*tier;
        defenseSkill=3+3*tier;
        EXP=2+tier;
        maxLvl=5*tier+4;
        setAppearance();
    }
    private void setAppearance(){
        switch(variant){
            case 0:spriteClass=RatSprite.class;break;
            case 1:spriteClass=SlimeSprite.class;break;
            case 2:spriteClass=CrabSprite.class;break;
            case 3:spriteClass=GuardSprite.class;break;
            case 4:spriteClass=GnollSprite.class;break;
            case 5:spriteClass=GuardSprite.class;break;
            case 6:spriteClass=DM200Sprite.class;break;
            case 7:spriteClass=SpinnerSprite.class;break;
            case 8:spriteClass=BatSprite.class;break;
            case 9:spriteClass=WarlockSprite.class;break;
            case 10:spriteClass=MonkSprite.class;break;
            case 11:spriteClass=GolemSprite.class;break;
            case 12:spriteClass=SuccubusSprite.class;break;
            case 13:spriteClass=RipperSprite.class;break;
            case 14:spriteClass=WarlockSprite.class;break;
            default:spriteClass=GnollSprite.class;
        }
    }
    @Override public String name(){return DungeonEvents.valid(variant)?DungeonEvents.BOSSES[variant]:"охотник подземелья";}
    @Override public String description(){
        return DungeonEvents.valid(variant)?DungeonEvents.ABILITIES[variant]:"Опасный бродячий противник. Победа завершит скрытое задание.";
    }
    @Override public CharSprite sprite(){
        CharSprite s=super.sprite();
        if(DungeonEvents.valid(variant)){
            // Reuse pixel animations with a distinct tint instead of unsafe custom animation casts.
            s.hardlight(variant%3==0?0xD5A76F:variant%3==1?0xA6D4A8:0xB5A6D8);
        }
        return s;
    }
    @Override public int damageRoll(){
        int dmg=Random.NormalIntRange(2+2*tier,6+3*tier);
        if(variant==3&&hits%3==2)dmg+=2+tier;
        if((variant==0||variant==14)&&HP<=HT/2)dmg+=tier;
        if(variant==6)dmg+=tier;
        return dmg;
    }
    @Override public int attackSkill(Char target){return 9+4*tier;}
    @Override public int drRoll(){
        return super.drRoll()+Random.NormalIntRange(0,tier)+(variant==2&&HP>HT/2?2+tier:0);
    }
    @Override public float speed(){return super.speed()*(variant==13?1.2f:1f);}
    @Override public float attackDelay(){
        float factor=(variant==3||variant==6)?1.35f:variant==13?0.85f:
            ((variant==0||variant==14)&&HP<=HT/2?0.85f:1f);
        return super.attackDelay()*factor;
    }
    @Override protected boolean act(){
        if(DungeonEvents.valid(variant)&&Dungeon.level!=null&&Dungeon.hero!=null&&
           Dungeon.hero.isAlive()&&alignment==Alignment.ENEMY&&paralysed<=0&&state==HUNTING){
            int distance=Dungeon.level.distance(pos,Dungeon.hero.pos);
            if(distance<=4&&Dungeon.level.heroFOV[pos]){
                turns++;
                if(variant==8&&charge){
                    charge=false;
                    if(distance<=2)Dungeon.hero.damage(2+tier,this);
                    GLog.w("Взрыв шахтёра!");
                }
                if(turns%5==0){
                    Hero hero=Dungeon.hero;
                    switch(variant){
                        case 0:
                            for(Mob m:Dungeon.level.mobs.toArray(new Mob[0]))
                                if(m!=this&&m.alignment==Alignment.ENEMY&&!Char.hasProp(m,Property.MINIBOSS)
                                  &&Dungeon.level.distance(m.pos,pos)<=5)m.beckon(hero.pos);
                            break;
                        case 1:if(distance<=2)Buff.affect(hero,Poison.class).set(2);break;
                        case 4:if(distance<=3){
                            if(turns%15==0)Buff.prolong(hero,Weakness.class,3);
                            else if(turns%15==5)Buff.prolong(hero,Chill.class,3);
                            else Buff.affect(hero,Poison.class).set(2);
                        }break;
                        case 5:if(distance<=2)Buff.prolong(hero,Vulnerable.class,3);break;
                        case 6:if(distance<=3){GLog.w("Каменный толчок!");Buff.prolong(hero,Slow.class,2);}break;
                        case 7:if(distance<=3)Buff.prolong(hero,Cripple.class,3);break;
                        case 8:charge=true;GLog.w("Шахтёр готовит взрыв. Отойдите!");break;
                        case 9:if(!summoned){
                            summoned=true;
                            Wraith w=Wraith.spawnAt(pos,Wraith.class);
                            if(w!=null){w.extendedRespawned=true;w.EXP=0;}
                        }break;
                        default:break;
                    }
                }
            }else if(variant==8){charge=false;}
            if(variant==14&&!phase&&HP<=HT/2){
                phase=true;Buff.affect(this,Barrier.class).setShield(4+tier*2);
                GLog.w("Падший страж перешёл во вторую фазу!");
            }
        }
        return super.act();
    }
    @Override public int attackProc(Char enemy,int damage){
        if(enemy==Dungeon.hero&&damage>0&&DungeonEvents.valid(variant)){
            hits++;
            switch(variant){
                case 1:if(hits%3==0)Buff.affect(enemy,Poison.class).set(2);break;
                case 3:if(hits%3==2)GLog.w("Палач заносит оружие для тяжёлого удара!");break;
                case 5:case 7:if(hits%3==0)Buff.prolong(enemy,Roots.class,2);break;
                case 10:if(hits%3==0)Buff.prolong(enemy,Weakness.class,3);break;
                case 12:
                    HP=Math.min(HT,HP+Math.min(tier,Math.max(1,damage/4)));
                    if(hits%3==0)Buff.prolong(enemy,Weakness.class,3);
                    break;
                default:break;
            }
        }
        return super.attackProc(enemy,damage);
    }
    @Override public int defenseProc(Char enemy,int damage){
        if(!extendedStandalone && enemy==Dungeon.hero && damage>0 && Dungeon.level.adjacent(pos,enemy.pos)
            && !(Dungeon.hero.belongings.attackingWeapon() instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon))
            Dungeon.level.extendedDuelHit=true;
        if(variant==10&&damage>0&&++parries%3==0){
            damage=Math.max(1,damage/2);GLog.w("Рыцарь парирует удар!");
        }
        return super.defenseProc(enemy,damage);
    }
    @Override public void damage(int damage,Object src){
        if(variant==11&&damage>0){
            boolean physical=src instanceof Char;
            if((HP>HT/2&&physical)||(HP<=HT/2&&!physical))damage=Math.max(1,Math.round(damage*0.7f));
        }
        super.damage(damage,src);
    }
    @Override public void notice(){
        super.notice();
        if(variant<0 && Dungeon.level.extendedEvent==1){
            Dungeon.level.extendedEvent=2;GLog.w("Следы охотника! Скрытое задание: победить охотника подземелья.");
        }
    }
    @Override public void die(Object cause){
        if(!extendedStandalone)LivingDungeon.victory(this);
        super.die(cause);
    }
    @Override public boolean reset(){state=WANDERING;return true;}
    @Override public void storeInBundle(Bundle b){
        super.storeInBundle(b);b.put("extended_hunter_tier",tier);b.put("extended_variant",variant);
        b.put("extended_turns",turns);b.put("extended_hits",hits);b.put("extended_parries",parries);
        b.put("extended_standalone",extendedStandalone);b.put("extended_phase",phase);b.put("extended_summoned",summoned);b.put("extended_charge",charge);
    }
    @Override public void restoreFromBundle(Bundle b){
        super.restoreFromBundle(b);
        tier=Math.max(1,Math.min(5,b.getInt("extended_hunter_tier")));
        variant=b.contains("extended_variant")?b.getInt("extended_variant"):-1;
        turns=b.getInt("extended_turns");hits=b.getInt("extended_hits");parries=b.getInt("extended_parries");
        extendedStandalone=b.getBoolean("extended_standalone");phase=b.getBoolean("extended_phase");summoned=b.getBoolean("extended_summoned");charge=b.getBoolean("extended_charge");
        defenseSkill=3+3*tier;EXP=2+tier;setAppearance();
    }
}
