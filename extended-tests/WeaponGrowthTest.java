import com.shatteredpixel.shatteredpixeldungeon.extended.WeaponGrowth;
public class WeaponGrowthTest {
    static int checks;
    static void eq(int expected,int got){checks++;if(expected!=got)throw new AssertionError(expected+" != "+got);}
    public static void main(String[] args){
        int[] xp={0,79,80,249,250,599,600};
        int[] stage={0,0,1,1,2,2,3}, bonus={0,0,1,1,1,1,2};
        for(int i=0;i<xp.length;i++){eq(stage[i],WeaponGrowth.stage(xp[i]));eq(bonus[i],WeaponGrowth.bonus(xp[i]));}
        eq(600,WeaponGrowth.gain(590,100)); eq(0,WeaponGrowth.gain(-1,-30)); eq(600,WeaponGrowth.gain(Integer.MAX_VALUE,Integer.MAX_VALUE));
        eq(0,WeaponGrowth.choose(249,0,1)); eq(1,WeaponGrowth.choose(250,0,1));eq(1,WeaponGrowth.choose(600,1,2));
        eq(0,WeaponGrowth.branch(600,3));eq(0,WeaponGrowth.branch(0,1));eq(2,WeaponGrowth.choose(250,0,2));
        eq(1,WeaponGrowth.finish(250,1,5,10,2));eq(0,WeaponGrowth.finish(250,1,6,10,2));eq(0,WeaponGrowth.finish(250,1,5,10,0));eq(0,WeaponGrowth.finish(250,2,5,10,2));
        eq(5,WeaponGrowth.guard(250,2,6));eq(5,WeaponGrowth.guard(250,2,5));eq(6,WeaponGrowth.guard(249,2,6));eq(6,WeaponGrowth.guard(250,1,6));
        System.out.println("PASS: "+checks+" checks");
    }
}
