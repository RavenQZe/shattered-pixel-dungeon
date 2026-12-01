// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.extended;
public final class WeaponGrowth {
    public static final int NONE=0, FINISHER=1, GUARD=2;
    public static final int MAX_XP=600, BRANCH_XP=250;
    private WeaponGrowth() {}
    public static int normalizeXP(int xp) { return Math.max(0, Math.min(MAX_XP, xp)); }
    public static int gain(int xp, int gained) { return normalizeXP(normalizeXP(xp)+Math.min(MAX_XP, Math.max(0,gained))); }
    public static int stage(int xp) { return xp>=600?3:xp>=250?2:xp>=80?1:0; }
    public static int bonus(int xp) { return xp>=600?2:xp>=80?1:0; }
    public static int branch(int xp,int choice) { return xp>=BRANCH_XP && (choice==FINISHER || choice==GUARD)?choice:NONE; }
    public static int choose(int xp,int current,int desired) {
        int existing=branch(xp,current);
        return existing!=NONE?existing:branch(xp,desired);
    }
    public static int next(int xp) { return xp<80?80:xp<250?250:MAX_XP; }
    public static int finish(int xp,int choice,int hp,int maxHp,int damage) {
        return branch(xp,choice)==FINISHER && damage>0 && hp>0 && (long)hp*2<=maxHp?1:0;
    }
    public static int guard(int xp,int choice,int damage) { return branch(xp,choice)==GUARD && damage>=6?damage-1:damage; }
}
