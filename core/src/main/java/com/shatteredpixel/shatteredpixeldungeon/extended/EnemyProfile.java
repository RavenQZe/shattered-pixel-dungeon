// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.extended;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.FerretTuft;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.util.HashMap;

public final class EnemyProfile {
    private EnemyProfile(){}
    // Base values transcribed from enemy constructors, damageRoll, drRoll and attackSkill in 4.0.3.
    // No combat rolls or random equipment generation while calculating the card.
    private static final HashMap<String,int[]> BASE=new HashMap<>();
    private static void add(String names,int hp,int min,int max,int drMin,int drMax,int acc,int eva){
        for(String name:names.split(" "))BASE.put(name,new int[]{hp,min,max,drMin,drMax,acc,eva});
    }
    static {
        add("Rat",8,1,4,0,1,8,2);
        add("Snake",4,1,4,0,0,10,25);
        add("Gnoll",12,1,6,0,2,10,4);
        add("Swarm",50,1,4,0,0,10,5);
        add("Crab",15,1,7,0,4,12,5);
        add("Slime CausticSlime",20,2,5,0,0,12,5);
        add("Skeleton",25,2,10,0,5,12,9);
        add("Thief Bandit",20,1,10,0,3,12,12);
        add("DM100",20,2,8,0,4,11,8);
        add("Guard",40,4,12,0,7,12,10);
        add("Necromancer SpectralNecromancer",40,-1,-1,0,5,-1,14);
        add("Bat",30,5,18,0,4,16,15);
        add("Brute",40,5,25,0,8,20,15);
        add("RedShaman BlueShaman PurpleShaman",35,5,10,0,6,18,15);
        add("Spinner",50,10,20,0,6,22,17);
        add("DM200",80,10,25,0,8,20,12);
        add("Ghoul",45,16,22,0,4,24,20);
        add("FireElemental FrostElemental ShockElemental ChaosElemental",60,20,25,0,5,25,20);
        add("Warlock",70,12,18,0,8,25,18);
        add("Monk",70,12,25,0,2,30,30);
        add("Golem",120,25,30,0,12,28,15);
        add("RipperDemon",60,15,25,0,4,30,22);
        add("DemonSpawner",120,-1,-1,0,12,-1,0);
        add("Succubus",80,25,30,0,10,40,25);
        add("Eye",100,20,30,0,10,30,20);
        add("Scorpio Acidic",110,30,40,0,16,36,24);
        add("Albino",12,1,4,0,1,8,2);
        add("GnollExile",24,1,10,0,1,15,6);
        add("HermitCrab",25,1,7,2,6,12,5);
        add("ArmoredBrute",40,5,25,4,12,20,15);
        add("DM201",120,15,25,0,8,20,12);
        add("Senior",70,16,25,0,2,30,30);
    }
    private static final String[] VARIABLE={"Wraith","TormentedSpirit","Piranha","PhantomPiranha","Mimic","GoldenMimic","EbonyMimic","CrystalMimic","Statue","ArmoredStatue","Guardian"};
    public static boolean supported(Class<?> c){
        if(!Mob.class.isAssignableFrom(c))return false;
        String n=c.getSimpleName();
        if(BASE.containsKey(n))return true;
        for(String v:VARIABLE)if(v.equals(n))return true;
        return false;
    }
    private static int[] values(String name,int d){
        if(BASE.containsKey(name))return BASE.get(name).clone();
        switch(name){
            case "Wraith":return new int[]{1,1+d/2,2+d,0,0,10+d,5*(10+d)};
            case "TormentedSpirit":int l=Math.round(1.5f*d);return new int[]{1,1+l/2,2+l,0,0,10+l,5*(10+l)};
            case "Piranha":case "PhantomPiranha":return new int[]{10+5*d,d,4+2*d,0,d,20+2*d,10+2*d};
            case "GoldenMimic":d=Math.round(d*1.33f); // fall through
            case "Mimic":case "EbonyMimic":case "CrystalMimic":return new int[]{6*(1+d),1+d,2+2*d,0,1+d/2,6+d,2+d/2};
            case "ArmoredStatue":return new int[]{30+10*d,-2,-2,-2,-2,-2,-2};
            case "Statue":case "Guardian":return new int[]{15+5*d,-2,-2,0,-2,-2,4+d};
            default:throw new IllegalArgumentException(name);
        }
    }
    public static float dodge(float accuracy,float evasion){
        if(evasion>=Char.INFINITE_EVASION)return 1f;
        if(accuracy>=Char.INFINITE_ACCURACY||evasion<=0)return 0f;
        if(accuracy<=0)return 1f;
        return accuracy>=evasion?evasion/(2*accuracy):1-accuracy/(2*evasion);
    }
    private static String span(int min,int max){
        if(min==-2||max==-2)return "зависит от экипировки";
        if(min<0)return "нет обычной атаки";
        return min==max?Integer.toString(min):min+"–"+max;
    }
    public static String text(Class<?> type){
        String n=type.getSimpleName();
        Hero h=Dungeon.hero;
        boolean inRun=h!=null&&h.isAlive()&&Dungeon.level!=null;
        int d=inRun?Math.max(1,Dungeon.depth):1;
        if(inRun&&(n.contains("Mimic")||n.equals("Wraith")||n.equals("TormentedSpirit")))d=Math.max(1,Dungeon.scalingDepth());
        int[] v=values(n,d);
        float acc=10;String ref="при точности 10";
        if(inRun&&HeroCombatStats.knownGear(h)){
            acc=h.extendedAccuracy();
            ref="против вашей точности "+(acc>=Char.INFINITE_ACCURACY?"∞":Integer.toString((int)acc));
        }
        float eva=v[6];
        if(inRun&&eva>=0)eva*=FerretTuft.evasionMultiplier();
        String chance=eva<0?"зависит от брони":Messages.decimalFormat("0.#",100*dodge(acc,eva))+"%";
        String s="Убийств: "+Bestiary.encounterCount(type)+"\nHP: "+v[0]+"\nАтака (урон): "+span(v[1],v[2])
            +"\nЗащита (поглощение): "+span(v[3],v[4])+"\nТочность: "+(v[5]<0?(v[5]==-2?"зависит от оружия":"—"):v[5])
            +"\nУклонение: "+(v[6]<0?"зависит от брони":v[6])
            +"\nШанс уворота: "+chance+"\n("+ref+")";
        if(!BASE.containsKey(n))s+="\nПример для глубины "+d+".";
        if(n.equals("Monk")||n.equals("Senior"))s+="\nКонцентрация: гарантированный уворот.";
        if(n.equals("Brute")||n.equals("ArmoredBrute"))s+="\nЯрость: 15–40 урона.";
        if(n.equals("Swarm"))s+="\nРой делит оставшееся здоровье при размножении.";
        if(n.equals("Necromancer")||n.equals("SpectralNecromancer"))s+="\nПризывает помощников.";
        if(n.equals("DemonSpawner"))s+="\nСоздаёт демонов.";
        if(n.equals("EbonyMimic"))s+="\nПервый удар из засады усилен.";
        return s;
    }
}
