// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.extended.WeaponGrowth;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
public final class WndEquipmentCompare {
    private WndEquipmentCompare(){}
    private static Item equipped(Item i){
        Hero h=Dungeon.hero;
        if(h==null) return null;
        if(i instanceof MeleeWeapon && h.belongings.weapon() instanceof MeleeWeapon) return h.belongings.weapon();
        if(i instanceof Armor) return h.belongings.armor();
        return null;
    }
    public static boolean available(Item i){Item e=equipped(i);return e!=null && e!=i;}
    public static String stats(Item i){
        if(i instanceof MeleeWeapon){
            MeleeWeapon w=(MeleeWeapon)i;
            int lo=w.levelKnown?w.augment.damageFactor(w.min()):w.min(0);
            int hi=w.levelKnown?w.augment.damageFactor(w.max()):w.max(0);
            int req=w.levelKnown?w.STRReq():w.STRReq(0);
            return "Урон: "+lo+"–"+hi+"; сила: "+req+"\nЭволюция: +"+(com.shatteredpixel.shatteredpixeldungeon.SPDSettings.extendedGrowth()?WeaponGrowth.bonus(w.extendedXP):0)+" урона"+(w.levelKnown?"":"\nУровень не известен, показана база.");
        }
        if(i instanceof Armor){
            Armor a=(Armor)i;
            return "Защита: "+(a.levelKnown?a.DRMin():a.DRMin(0))+"–"+(a.levelKnown?a.DRMax():a.DRMax(0))+"; сила: "+(a.levelKnown?a.STRReq():a.STRReq(0))+(a.levelKnown?"":"\nУровень не известен, показана база.");
        }
        return "";
    }
    public static void open(Item i){
        Item e=equipped(i);
        if(e==null || e==i) return;
        GameScene.show(new WndOptions("Сравнение", "Надето: "+e.title()+"\n"+stats(e)+"\n\nВыбрано: "+i.title()+"\n"+stats(i)+"\n\nБез учёта всех талантов, эффектов и цели.","Закрыть"));
    }
}
