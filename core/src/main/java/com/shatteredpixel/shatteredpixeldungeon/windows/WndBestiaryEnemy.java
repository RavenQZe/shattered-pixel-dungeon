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
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.TextureCache;
import com.watabou.utils.PointF;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.extended.HumanizedArt;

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
        Image thumb=SPDSettings.humanizedBestiary()?HumanizedArt.thumb(type):null;
        Image portrait=thumb!=null?thumb:new Image(full);
        float scale=thumb!=null?32f/Math.max(portrait.width,portrait.height):Math.max(1,Math.min(3,(int)(32/Math.max(portrait.width,portrait.height))));
        portrait.scale=new PointF(scale,scale);
        IconButton image=new IconButton(portrait){
            @Override protected void onClick(){show(new FullSprite(type,full,name));}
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
        private Pixmap artKey;
        FullSprite(Class<?> type,Image full,String name){
            if(SPDSettings.humanizedBestiary())artKey=HumanizedArt.full(type);
            int width=artKey!=null?Math.min(240,(int)PixelScene.uiCamera.width-18):(PixelScene.landscape()?152:136);
            RenderedTextBlock title=PixelScene.renderTextBlock(name,9);
            title.hardlight(TITLE_COLOR);title.maxWidth(width);title.setPos(0,0);add(title);
            Image image=artKey!=null?new Image(artKey):new Image(full);
            float maxH=artKey!=null?Math.max(40,PixelScene.uiCamera.height-60-title.height()):88;
            float scale=Math.min((width-8)/image.width,maxH/image.height);
            if(artKey==null)scale=Math.max(1,Math.min(8,(int)scale));
            image.scale=new PointF(scale,scale);
            image.x=(width-image.width())/2;image.y=title.bottom()+6;
            PixelScene.align(image);add(image);
            RedButton close=new RedButton("Назад"){@Override protected void onClick(){hide();}};
            close.setRect(0,image.y+image.height()+6,width,18);add(close);
            resize(width,(int)Math.ceil(close.bottom()));
        }
        @Override public void destroy(){
            super.destroy();
            if(artKey!=null&&TextureCache.contains(artKey))TextureCache.remove(artKey);
            artKey=null;
        }
    }
}
