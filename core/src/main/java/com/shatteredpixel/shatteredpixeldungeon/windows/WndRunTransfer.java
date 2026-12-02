// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.extended.RunTransfer;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.watabou.noosa.Game;
import java.io.*;

public final class WndRunTransfer {
    private static boolean busy;
    private static final String ZIP="extended-runs.zip";
    private WndRunTransfer(){}
    private static void msg(String text){
        ShatteredPixelDungeon.scene().addToFront(new WndOptions("Сохранения",text,"OK"));
    }
    public static void open(){
        if(!(ShatteredPixelDungeon.scene() instanceof TitleScene)){msg("Вернитесь в главное меню.");return;}
        if(busy){msg("Перенос уже выполняется.");return;}
        ShatteredPixelDungeon.scene().addToFront(new WndOptions("Перенос прохождений",
            "Импорт только в свободные слоты, без удаления старых файлов. Прямое копирование требует root. Перед ним полностью закройте оригинальную игру.",
            "Из оригинала (root)","Импорт ZIP","Экспорт ZIP","Отмена"){
            @Override protected void onSelect(int i){
                if(i==0)ShatteredPixelDungeon.scene().addToFront(new WndOptions("Доступ root",
                    "Будет прочитана только папка прохождений оригинальной игры. Оригинальные файлы не изменяются. Разрешите запрос root, если появится.",
                    "Копировать","Отмена"){
                    @Override protected void onSelect(int j){if(j==0)start(true,null,false);}
                });
                else if(i==1||i==2){
                    final boolean export=i==2;
                    ShatteredPixelDungeon.scene().addToFront(new WndOptions(export?"Экспорт ZIP":"Импорт ZIP",
                        export?"Выберите папку. Архив extended-runs.zip в ней будет заменён.":"Поместите extended-runs.zip с папками game1, game2 и т. д. в выбранную папку.",
                        "Выбрать папку","Отмена"){
                        @Override protected void onSelect(int j){
                            if(j==0)Game.platform.createExternalDataFolder("Shattered Backups",folder->{
                                ShatteredPixelDungeon.runOnRenderThread(()->{
                                    if(folder!=null)start(false,folder,export);
                                });
                            });
                        }
                    });
                }
            }
        });
    }
    private static void start(boolean root,String folder,boolean export){
        if(busy||!(ShatteredPixelDungeon.scene() instanceof TitleScene))return;
        busy=true;
        msg(root?"Запрошен root. Не запускайте прохождение до завершения.":"Обработка архива. Не запускайте прохождение до завершения.");
        if(export){
            try(OutputStream out=Game.platform.writeExternalDataFile(folder,ZIP)){
                if(out==null)throw new IOException("Не удалось открыть файл.");
                msg("Экспортировано прохождений: "+RunTransfer.exportRuns(out)+"\nФайл: "+ZIP);
            }catch(Exception e){msg("Ошибка экспорта: "+e.getMessage());}finally{busy=false;}
            return;
        }
        new Thread(()->{
            File stage=null;String error=null;
            try{
                stage=RunTransfer.stage();
                try(InputStream in=root?Game.platform.openOriginalRunArchive():Game.platform.readExternalDataFile(folder,ZIP)){
                    if(in==null)throw new IOException("Файл не найден.");
                    if(root)RunTransfer.extractTar(in,stage);else RunTransfer.extractZip(in,stage);
                }
            }catch(Exception e){error=e.getMessage()==null?"Не удалось прочитать данные.":e.getMessage();}
            final File ready=stage;final String failure=error;
            ShatteredPixelDungeon.runOnRenderThread(()->{
                try{
                    if(!(ShatteredPixelDungeon.scene() instanceof TitleScene))return;
                    msg(failure!=null?"Ошибка импорта: "+failure:RunTransfer.install(ready));
                }catch(Exception e){msg("Ошибка импорта: "+e.getMessage());}
                finally{RunTransfer.discard(ready);busy=false;}
            });
        },"run-transfer").start();
    }
}
