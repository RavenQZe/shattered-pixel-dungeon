// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.extended;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Lucky;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ThirteenLeafClover;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public final class HeroCombatStats {
    private HeroCombatStats(){}
    private static String num(float n){return Messages.decimalFormat("0.##",n);}
    private static String pct(float n){return num(n*100)+"%";}
    private static String range(int lo,int hi){return Math.max(0,lo)+"–"+Math.max(0,hi);}
    private static boolean known(Item i){return i==null||i.isIdentified();}
    private static boolean knownGear(Hero h){
        return known(h.belongings.weapon())&&known(h.belongings.secondWep())&&known(h.belongings.armor())
            &&known(h.belongings.ring())&&known(h.belongings.misc())&&known(h.belongings.artifact());
    }
    private static float timeScale(Hero h){
        float s=h.buff(Slow.class)!=null?0.5f:h.buff(Chill.class)!=null?h.buff(Chill.class).speedFactor():1f;
        if(h.buff(Speed.class)!=null)s*=2f;return s;
    }
    public static String attack(Hero h){
        if(!knownGear(h))return "Для точных боевых характеристик опознайте надетую экипировку.\n\nНе раскрываем скрытые улучшения, проклятия и свойства.";
        KindOfWeapon w=h.belongings.attackingWeapon();
        boolean unarmed=RingOfForce.fightingUnarmed(h);
        int lo,hi,growth=0,finisher=0;
        if(unarmed){
            int[] r=RingOfForce.extendedUnarmedRange(h);lo=r[0];hi=r[1];
            if(w instanceof Weapon&&RingOfForce.unarmedGetsWeaponAugment(h)){
                lo=((Weapon)w).augment.damageFactor(lo);hi=((Weapon)w).augment.damageFactor(hi);
            }
        }else{
            lo=w.min();hi=w.max();
            int bonus=Ring.getBuffedBonus(h,RingOfForce.Force.class);
            int tier=w instanceof MeleeWeapon?((MeleeWeapon)w).tier:w instanceof MissileWeapon?((MissileWeapon)w).tier:1;
            int other=(int)(bonus*(tier+1)/2f);
            int bLo=Math.min(bonus,other),bHi=Math.max(bonus,other);
            if(w instanceof Weapon){
                Weapon wep=(Weapon)w;
                lo=wep.augment.damageFactor(lo);hi=wep.augment.damageFactor(hi)+Math.max(0,h.STR()-wep.STRReq());
                if(w instanceof MeleeWeapon){
                    bLo=wep.augment.damageFactor(bLo);bHi=wep.augment.damageFactor(bHi);
                    if(SPDSettings.extendedGrowth()){
                        growth=WeaponGrowth.bonus(w.extendedXP);
                        finisher=WeaponGrowth.branch(w.extendedXP,w.extendedBranch)==1?1:0;
                    }
                }
            }
            lo+=bLo;hi+=bHi;
        }
        PhysicalEmpower emp=h.buff(PhysicalEmpower.class);
        if(emp!=null){lo+=emp.dmgBoost;hi+=emp.dmgBoost;}
        if(h.heroClass!=HeroClass.DUELIST&&h.hasTalent(Talent.WEAPON_RECHARGING)
           &&(h.buff(Recharging.class)!=null||h.buff(ArtifactRecharge.class)!=null)){
            float f=1.025f+.025f*h.pointsInTalent(Talent.WEAPON_RECHARGING);lo=Math.round(lo*f);hi=Math.round(hi*f);
        }
        Berserk rage=h.buff(Berserk.class);
        if(rage!=null){lo=Math.round(rage.damageFactor(lo));hi=Math.round(rage.damageFactor(hi));}
        if(h.buff(Fury.class)!=null){lo=Math.round(lo*1.5f);hi=Math.round(hi*1.5f);}
        float delay=h.extendedAttackDelay()/timeScale(h);
        float move=h.extendedMoveSpeed()*timeScale(h);
        int acu=h.extendedAccuracy();
        return "_Атака_\nУрон до защиты цели: "+range(lo,hi)+"\nТочность: "+(acu>=Char.INFINITE_ACCURACY?"гарантия*":acu)
            +"\nСкорость атаки: "+(delay<=0?"следующая атака мгновенная":num(1f/delay)+" уд./ход")
            +"\nВремя атаки: "+num(delay)+" хода\nСкорость движения: "+num(move)+" кл./ход"
            +"\n\nЭволюция: +"+growth+" после брони"+(finisher>0?"\nДобивание: ещё +1 по раненым":"")
            +"\n\n* Обычный удар. Не учитываются цель, внезапная атака, некоторые таланты, особые атаки и случайные зачарования.";
    }
    public static String defense(Hero h){
        if(!knownGear(h))return "Для точной защиты опознайте надетую экипировку.";
        int lo=0,hi=Barkskin.currentLevel(h);
        Armor a=h.belongings.armor();
        if(a!=null){int penalty=2*Math.max(0,a.STRReq()-h.STR());lo+=Math.max(0,a.DRMin()-penalty);hi+=Math.max(0,a.DRMax()-penalty);}
        KindOfWeapon w=h.belongings.weapon();
        if(w instanceof Weapon&&!RingOfForce.fightingUnarmed(h)){
            hi+=Math.max(0,w.defenseFactor(h)-2*Math.max(0,((Weapon)w).STRReq()-h.STR()));
        }
        HoldFast hold=h.buff(HoldFast.class);
        if(hold!=null){lo+=hold.armorBonus();hi+=hold.armorBonus();}
        int evade=h.extendedEvasion();
        int lvl=h.glyphLevel(AntiMagic.class);
        float factor=Armor.Glyph.genericProcChanceMultiplier(h);
        int ml=lvl<0?0:Math.round(lvl*factor),mh=lvl<0?0:Math.round((3+lvl*1.5f)*factor);
        ArcaneArmor arc=h.buff(ArcaneArmor.class);if(arc!=null)mh+=arc.level();
        return "_Защита_\nФизическое поглощение: "+range(lo,hi)+"\nУклонение: "+(evade>=Char.INFINITE_EVASION?"гарантия*":evade)
            +"\nЩит (текущий): "+h.shielding()+"\n\n_Магическая защита_\nПоглощение магии: "+range(ml,mh)
            +"\nСопротивление стихиям (кольцо): "+pct(1-RingOfElements.elementalPowerMultiplier(h))
            +"\nМагический снаряд: "+resist(h,WandOfMagicMissile.class)+"\nОгонь: "+resist(h,Burning.class)
            +"\nЯд: "+resist(h,Poison.class)+"\nХолод: "+resist(h,Frost.class)
            +"\nЭлектричество: "+resist(h,Electricity.class)+"\nТоксичный газ: "+resist(h,ToxicGas.class)
            +"\n\nПоглощение магии действует только на поддерживаемые источники. Сопротивления могут сокращать силу или длительность эффекта. Уклонение зависит от атакующего.";
    }
    private static String resist(Hero h,Class<?> effect){return h.isImmune(effect)?"иммунитет":pct(1-h.resist(effect));}
    public static String loot(Hero h){
        float clover=ThirteenLeafClover.alterHeroDamageChance();
        String s="_Удача и добыча_\nКлевер: "+pct(clover)+" бросков заменяются крайним значением"
            +"\nМаксимальный результат (клевер): "+pct(clover*.6f)+"\nМинимальный результат (клевер): "+pct(clover*.4f);
        if(!knownGear(h))return s+"\n\nТочный бонус добычи и зачарования: опознайте экипировку.";
        float ring=RingOfWealth.dropChanceMultiplier(h), shard=ShardOfOblivion.lootChanceMultiplier();
        float total=Mob.extendedLootMultiplier();
        s+="\n\nКольцо богатства: "+pct(ring-1)+"\nОсколок забвения: "+pct(shard-1)
           +"\nОбщий множитель лута: ×"+num(total)+" ("+pct(total-1)+" к базе)";
        KindOfWeapon w=h.belongings.attackingWeapon();
        float lucky=0;
        if(w instanceof Weapon && ((Weapon)w).hasEnchant(Lucky.class,h)){
            int lvl=Math.max(0,w.buffedLvl());
            float m=RingOfArcana.enchantPowerMultiplier(h);
            Berserk rage=h.buff(Berserk.class);if(rage!=null)m=rage.enchantFactor(m);
            lucky=Math.min(1,(lvl+4f)/(lvl+40f)*m);
        }
        s+="\nУдача (шанс зачарования): "+pct(lucky)
           +"\n\n_Примеры обычной добычи_\nБаза 10% → "+pct(Math.min(1,.1f*total))
           +"\nБаза 25% → "+pct(Math.min(1,.25f*total))+"\nБаза 50% → "+pct(Math.min(1,.5f*total))
           +"\n\nЧемпионы и мини-боссы: 100% дополнительной награды при соблюдении условий мода."
           +"\n\nУниверсального шанса лута нет: он зависит от врага, уровня героя и лимитов. Дополнительные награды кольца богатства и ситуативные усиления удачи считаются отдельно.";
        return s;
    }
}
