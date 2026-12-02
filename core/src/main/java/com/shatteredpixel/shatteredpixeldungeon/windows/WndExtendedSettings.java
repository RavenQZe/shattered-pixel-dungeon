// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
public final class WndExtendedSettings {
    private WndExtendedSettings(){}
    private static String state(boolean enabled){return enabled?"вкл.":"выкл.";}
    public static void open(){
        GameScene.show(new WndOptions("Модификации", "Эволюция при отключении не начисляет опыт и не даёт бонусов. Накопленный опыт сохраняется.",
            "Алхимия: "+state(SPDSettings.extendedAlchemy()),
            "Интерфейс: "+state(SPDSettings.extendedInterface()),
            "Эволюция: "+state(SPDSettings.extendedGrowth()),"События: "+state(SPDSettings.extendedEvents()),"Награды: "+state(SPDSettings.extendedRewards()),"Закрыть"){
            @Override protected void onSelect(int i){
                if(i==0)SPDSettings.extendedAlchemy(!SPDSettings.extendedAlchemy());
                else if(i==1)SPDSettings.extendedInterface(!SPDSettings.extendedInterface());
                else if(i==2)SPDSettings.extendedGrowth(!SPDSettings.extendedGrowth());
                else if(i==3)SPDSettings.extendedEvents(!SPDSettings.extendedEvents());
                else if(i==4)SPDSettings.extendedRewards(!SPDSettings.extendedRewards());
                else return;
                open();
            }
        });
    }
}
