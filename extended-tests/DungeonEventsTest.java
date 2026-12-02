import com.shatteredpixel.shatteredpixeldungeon.extended.DungeonEvents;
import java.util.*;
public class DungeonEventsTest {
    private static int checks;
    private static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        check(DungeonEvents.BOSSES.length==15);check(DungeonEvents.EVENTS.length==12);check(DungeonEvents.QUESTS.length==7);
        Set<Integer> events=new HashSet<>(),quests=new HashSet<>();
        for(int i=0;i<15;i++){
            check(DungeonEvents.valid(i));events.add(DungeonEvents.EVENT[i]);quests.add(DungeonEvents.QUEST[i]);
            check(!DungeonEvents.RUMORS[i].isEmpty());check(!DungeonEvents.ABILITIES[i].isEmpty());
        }
        check(events.size()==12);check(quests.size()==7);check(!DungeonEvents.valid(-1));check(!DungeonEvents.valid(15));
        Random rng=new Random(42);
        for(int d=1;d<=24;d++)for(int k=0;k<50;k++)check(DungeonEvents.choose(d,rng)/3==DungeonEvents.region(d));
        for(int q=0;q<7;q++){
            int all=(1<<DungeonEvents.needed(q))-1;
            check(!DungeonEvents.allClues(q,0));check(DungeonEvents.allClues(q,all));
            check(DungeonEvents.victory(q,0,true)==4);
            check(DungeonEvents.victory(q,all,true)==(DungeonEvents.RETURN[q]?4:3));
            if(q==6)check(DungeonEvents.victory(q,all,false)==5);
        }
        System.out.println("PASS: "+checks+" event and quest rule checks");
    }
}
