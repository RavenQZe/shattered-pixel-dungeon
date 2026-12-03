// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.extended.WeaponGrowth;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
public final class WndExtendedHero {
    private WndExtendedHero(){}
    public static void open(){
        Hero h=Dungeon.hero;
        if(h==null || !h.isAlive())return;
        Item weapon=h.belongings.weapon(), armor=h.belongings.armor();
        String stats="Уровень: "+h.lvl+"\nЗдоровье: "+h.HP+" / "+h.HT+"\nСила: "+h.STR()+"\nОпыт: "+h.exp+" / "+h.maxExp()+"\n\nОружие: "+(weapon==null?"нет":weapon.title())+"\nБроня: "+(armor==null?"нет":armor.title());
        GameScene.show(new WndOptions("Герой",stats,"Атака и скорость","Защита и сопротивления","Удача и добыча","Экипировка и эволюция","Закрыть"){
            @Override protected void onSelect(int i){
                if(i==0)page("Атака",com.shatteredpixel.shatteredpixeldungeon.extended.HeroCombatStats.attack(h));
                else if(i==1)page("Защита",com.shatteredpixel.shatteredpixeldungeon.extended.HeroCombatStats.defense(h));
                else if(i==2)page("Удача",com.shatteredpixel.shatteredpixeldungeon.extended.HeroCombatStats.loot(h));
                else if(i==3)equipment(h);
            }
        });
    }
    private static void page(String title,String text){
        GameScene.show(new WndOptions(title,text,"Назад","Закрыть"){
            @Override protected void onSelect(int i){if(i==0)open();}
        });
    }
    private static void equipment(Hero h){
        Item weapon=h.belongings.weapon(), armor=h.belongings.armor();
        String stats=(armor==null?"Броня: нет":"Броня: "+armor.title()+"\n"+WndEquipmentCompare.stats(armor))
            +"\n\n"+(weapon==null?"Оружие: нет":"Оружие: "+weapon.title()+"\n"+WndEquipmentCompare.stats(weapon));
        if(weapon instanceof MeleeWeapon){
            stats+="\n\n"+description(weapon);
            if(com.shatteredpixel.shatteredpixeldungeon.SPDSettings.extendedGrowth() && WeaponGrowth.branch(weapon.extendedXP,weapon.extendedBranch)==0 && weapon.extendedXP>=WeaponGrowth.BRANCH_XP){
                GameScene.show(new WndOptions("Экипировка",stats,"Выбрать ветку","Назад","Закрыть"){
                    @Override protected void onSelect(int i){if(i==0)choose(weapon);else if(i==1)open();}
                });return;
            }
        }
        page("Экипировка",stats);
    }
    public static String description(Item w){
        int b=WeaponGrowth.branch(w.extendedXP,w.extendedBranch);
        return "Эволюция"+(com.shatteredpixel.shatteredpixeldungeon.SPDSettings.extendedGrowth()?"":" (выкл.)")+": "+WeaponGrowth.stage(w.extendedXP)+"/3\nОпыт оружия: "+w.extendedXP+" / "+WeaponGrowth.next(w.extendedXP)+"\nБонус урона: +"+WeaponGrowth.bonus(w.extendedXP)+"\nВетка: "+(b==1?"Добивание":b==2?"Защита":"не выбрана");
    }
    private static void choose(Item w){
        GameScene.show(new WndOptions("Эволюция оружия","Выбор постоянный.\nДобивание: +1 урона по врагу с половиной здоровья или меньше.\nЗащита: -1 полученного урона при ударе от 6 ед.","Добивание","Защита","Отмена"){
            @Override protected void onSelect(int i){
                if(i<2 && Dungeon.hero!=null && Dungeon.hero.isAlive() && Dungeon.hero.belongings.weapon()==w){
                    w.extendedBranch=WeaponGrowth.choose(w.extendedXP,w.extendedBranch,i+1);
                }
                open();
            }
        });
    }
}
