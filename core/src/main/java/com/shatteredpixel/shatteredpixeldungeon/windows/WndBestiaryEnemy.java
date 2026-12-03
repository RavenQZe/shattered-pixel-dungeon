// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.extended.EnemyProfile;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

public class WndBestiaryEnemy extends Window {
    private static void show(Window w){
        if(ShatteredPixelDungeon.scene() instanceof GameScene)GameScene.show(w);
        else ShatteredPixelDungeon.scene().addToFront(w);
    }
    public WndBestiaryEnemy(Class<?> type,Image full,String name,String description,boolean seen){
        int width=PixelScene.landscape()?176:136;
        RenderedTextBlock title=PixelScene.renderTextBlock(name,9);
        title.hardlight(TITLE_COLOR);title.maxWidth(width);title.setPos(0,0);add(title);
        float y=title.bottom()+3;
        Image portrait=new Image(full);
        int scale=Math.max(1,Math.min(3,(int)(32/Math.max(portrait.width(),portrait.height()))));
        portrait.scale.set(scale);
        IconButton image=new IconButton(portrait){
            @Override protected void onClick(){show(new FullSprite(full,name));}
        };
        image.setRect(0,y,36,36);add(image);
        RenderedTextBlock status=PixelScene.renderTextBlock((seen?"Встречен":"Ещё не встречен")+"\nНажмите на изображение для увеличения",6);
        status.maxWidth(width-40);status.setPos(40,y+3);add(status);
        y=Math.max(image.bottom(),status.bottom())+3;
        RenderedTextBlock stats=PixelScene.renderTextBlock(EnemyProfile.text(type),6);
        stats.maxWidth(width);stats.setPos(0,y);add(stats);y=stats.bottom()+3;
        RedButton details=new RedButton("Описание и особенности"){
            @Override protected void onClick(){show(new WndTitledMessage(new Image(full),name,description+"\n\nПараметры в карточке базовые: особые атаки, чемпионские эффекты, внезапные удары, восхождение и текущие эффекты могут менять результат."));}
        };
        details.setRect(0,y,width,18);add(details);y=details.bottom()+2;
        RedButton close=new RedButton("Закрыть"){
            @Override protected void onClick(){hide();}
        };
        close.setRect(0,y,width,18);add(close);resize(width,(int)Math.ceil(close.bottom()));
    }
    private static final class FullSprite extends Window {
        FullSprite(Image full,String name){
            int width=PixelScene.landscape()?152:136;
            RenderedTextBlock title=PixelScene.renderTextBlock(name,9);
            title.hardlight(TITLE_COLOR);title.maxWidth(width);title.setPos(0,0);add(title);
            Image image=new Image(full);
            int scale=Math.max(1,Math.min(8,(int)Math.min((width-8)/image.width(),88/image.height())));
            image.scale.set(scale);
            image.x=(width-image.width())/2;image.y=title.bottom()+6;
            PixelScene.align(image);add(image);
            RedButton close=new RedButton("Назад"){@Override protected void onClick(){hide();}};
            close.setRect(0,image.y+image.height()+6,width,18);add(close);
            resize(width,(int)Math.ceil(close.bottom()));
        }
    }
}
