package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.extended.DevTools;
import com.shatteredpixel.shatteredpixeldungeon.extended.DungeonEvents;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
public final class WndDeveloper {
    private WndDeveloper(){}
    public static void open(){
        if(!DevTools.testRun())return;
        GameScene.show(new WndOptions("Разработчик — тест","Только в тестовом прохождении. Выберите проверку.",
            "Создать мини-босса","Создать событие и задание","Создать чемпиона","Дверь-мимик","Скрытый предмет","Подзорная труба","Зуб мимика","Закрыть"){
            @Override protected void onSelect(int i){
                if(i==0||i==1){regions(i==1);return;}
                String message;
                switch(i){
                    case 2:message=DevTools.champion();break;
                    case 3:message=DevTools.mimic();break;
                    case 4:message=DevTools.hidden();break;
                    case 5:message=DevTools.trinket(false);break;
                    case 6:message=DevTools.trinket(true);break;
                    default:return;
                }
                GameScene.show(new WndMessage(message));
            }
        });
    }
    private static void regions(boolean chain){
        GameScene.show(new WndOptions("Регион","Выберите группу противников.","Канализация","Тюрьма","Пещеры","Город дворфов","Чертоги","Назад"){
            @Override protected void onSelect(int i){if(i<5)variants(i,chain);else open();}
        });
    }
    private static void variants(int region,boolean chain){
        int n=region*3;
        GameScene.show(new WndOptions(chain?"Событие":"Мини-босс","Сила противника соответствует текущему этажу.",
            DungeonEvents.BOSSES[n],DungeonEvents.BOSSES[n+1],DungeonEvents.BOSSES[n+2],"Назад"){
            @Override protected void onSelect(int i){
                if(i<3)GameScene.show(new WndMessage(DevTools.boss(n+i,chain)));
                else regions(chain);
            }
        });
    }
}
