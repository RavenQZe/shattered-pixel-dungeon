// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickRecipe;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import java.util.ArrayList;
public class WndAlchemyAssistant extends Window {
    private static final String[] MODES={"Доступные", "Почти готово", "Все рецепты"};
    private final int PAGE_SIZE=PixelScene.landscape()?2:3;
    private final int width=PixelScene.landscape()?144:120;
    private float y=0;
    public static void open(int mode,int page) {
        if (Dungeon.hero!=null && Dungeon.hero.isAlive()) GameScene.show(new WndAlchemyAssistant(mode,page));
    }
    public WndAlchemyAssistant(int mode,int page) {
        ArrayList<QuickRecipe> list=new ArrayList<>();
        for (int category=0;category<9;category++) {
            for (QuickRecipe r:QuickRecipe.getRecipes(category)) {
                if (r==null) continue;
                r.extendedReadOnly();
                boolean ingredients=r.extendedCanMake();
                boolean ready=ingredients && r.extendedEnergy()<=Dungeon.energy;
                boolean near=!ready && r.extendedMatched()>0;
                if (mode==2 || (mode==0 && ready) || (mode==1 && near)) list.add(r);
                else r.destroy();
            }
        }
        final int pages=Math.max(1,(list.size()+PAGE_SIZE-1)/PAGE_SIZE);
        final int selected=Math.max(0,Math.min(pages-1,page));
        text("Алхимия | "+Dungeon.energy+" энергии",8,TITLE_COLOR);
        button(MODES[mode]+" ("+list.size()+")",0,y,width,()->{hide();open((mode+1)%3,0);});
        y+=20;
        if(list.isEmpty()) text("Нет подходящих рецептов. Смените фильтр.",6,0xCCCCCC);
        for(int i=0;i<list.size();i++) {
            QuickRecipe r=list.get(i);
            if(i/PAGE_SIZE!=selected){r.destroy();continue;}
            text(r.extendedName(),6,TITLE_COLOR);
            add(r);
            r.setPos((width-r.width())/2,y);
            y+=17;
            boolean ready=r.extendedCanMake() && r.extendedEnergy()<=Dungeon.energy;
            text(r.extendedCounts()+" | Э: "+r.extendedEnergy()+(ready?" | OK":""),6,ready?0x88DD88:0xE2B36A);
        }
        text("Стр. "+(selected+1)+"/"+pages+". Только просмотр.",6,0xCCCCCC);
        RedButton prev=button("Назад",0,y,(width-2)/2,()->{hide();open(mode,selected-1);});
        RedButton next=button("Далее",(width+2)/2,y,(width-2)/2,()->{hide();open(mode,selected+1);});
        prev.enable(selected>0); next.enable(selected+1<pages);
        y+=18;
        resize(width,(int)Math.ceil(y));
    }
    private void text(String s,int size,int color){
        RenderedTextBlock t=PixelScene.renderTextBlock(s,size);
        t.maxWidth(width); t.hardlight(color); t.setPos(0,y); add(t); y=t.bottom()+2;
    }
    private RedButton button(String s,int x,float y,int w,Runnable action){
        RedButton b=new RedButton(s){@Override protected void onClick(){action.run();}};
        b.setRect(x,y,w,18);add(b);return b;
    }
}
