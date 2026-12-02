// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.extended;

import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public final class RunTransfer {
    private static final long FILE_LIMIT=16L*1024*1024, TOTAL_LIMIT=128L*1024*1024;
    private static final int ENTRY_LIMIT=1024;
    private static final String FILE_PATTERN="(?:game\\.dat|depth-?\\d+(?:-branch-?\\d+)?\\.dat)";
    private static final String PATH_PATTERN="game[1-9]\\d?/"+FILE_PATTERN;
    private RunTransfer(){}
    public static File stage() throws IOException {
        File root=FileUtils.getFileHandle("game1").file().getParentFile();
        File d=new File(root,"run-transfer-"+UUID.randomUUID());
        if(!d.mkdir())throw new IOException("Не удалось создать временную папку.");
        return d;
    }
    public static void discard(File f){
        if(f==null)return;
        if(f.isDirectory()){File[] a=f.listFiles();if(a!=null)for(File c:a)discard(c);}
        f.delete();
    }
    private static File entry(File stage,String name) throws IOException {
        if(!name.matches(PATH_PATTERN))return null;
        File out=new File(stage,name);
        if(out.exists())throw new IOException("Повторяющийся файл.");
        if(!out.getParentFile().isDirectory()&&!out.getParentFile().mkdir())throw new IOException("Ошибка записи.");
        return out;
    }
    private static long copy(InputStream in,OutputStream out,long size,long max) throws IOException {
        byte[] buffer=new byte[8192];long n=0;
        while(size<0 || n<size){
            int want=(int)Math.min(buffer.length,size<0?buffer.length:size-n);
            int k=in.read(buffer,0,want);
            if(k<0){if(size>=0)throw new EOFException("Неполный архив.");break;}
            if(k==0)continue;
            n+=k;if(n>max)throw new IOException("Превышен размер архива.");
            if(out!=null)out.write(buffer,0,k);
        }
        return n;
    }
    public static void extractZip(InputStream stream,File stage) throws IOException {
        long total=0;int count=0;
        try(ZipInputStream zip=new ZipInputStream(new BufferedInputStream(stream))){
            ZipEntry z;
            while((z=zip.getNextEntry())!=null){
                if(++count>ENTRY_LIMIT)throw new IOException("Слишком много файлов.");
                File f=z.isDirectory()?null:entry(stage,z.getName());
                if(f==null)total+=copy(zip,null,-1,Math.min(FILE_LIMIT,TOTAL_LIMIT-total));
                else try(OutputStream out=new FileOutputStream(f)){total+=copy(zip,out,-1,Math.min(FILE_LIMIT,TOTAL_LIMIT-total));}
                zip.closeEntry();
            }
        }
    }
    private static String tarName(byte[] h,int start,int len) throws IOException {
        int end=start;while(end<start+len&&h[end]!=0)end++;
        return new String(h,start,end-start,"UTF-8");
    }
    public static void extractTar(InputStream stream,File stage) throws IOException {
        long total=0;int count=0;
        try(DataInputStream in=new DataInputStream(new BufferedInputStream(stream))){
            byte[] h=new byte[512];
            while(true){
                in.readFully(h);
                boolean zero=true;for(byte b:h)if(b!=0){zero=false;break;}
                if(zero){copy(in,null,-1,1024*1024);break;}
                if(++count>ENTRY_LIMIT)throw new IOException("Слишком много файлов.");
                String name=tarName(h,0,100);
                if(name.startsWith("./"))name=name.substring(2);
                long size;
                try{size=Long.parseLong(tarName(h,124,12).trim(),8);}catch(Exception e){throw new IOException("Некорректный TAR.");}
                if(size<0 || size>FILE_LIMIT || total+size>TOTAL_LIMIT)throw new IOException("Превышен размер архива.");
                File f=(h[156]==0||h[156]=='0')?entry(stage,name):null;
                if(f==null)copy(in,null,size,FILE_LIMIT);
                else try(OutputStream out=new FileOutputStream(f)){copy(in,out,size,FILE_LIMIT);}
                total+=size;
                copy(in,null,(512-size%512)%512,512);
            }
        }
    }
    private static Bundle read(File f) throws IOException {
        try(InputStream in=new FileInputStream(f)){return Bundle.read(in);}
    }
    private static boolean valid(File dir){
        try{
            File g=new File(dir,"game.dat");
            if(g.length()<=1)return false;
            Bundle b=read(g);
            int v=b.getInt("version"),depth=b.getInt("depth"),branch=b.getInt("branch");
            if(v<ShatteredPixelDungeon.v3_1_1||v>Game.versionCode||!b.contains("hero")||depth<=0)return false;
            String level="depth"+depth+(branch==0?"":"-branch"+branch)+".dat";
            File current=new File(dir,level);
            if(!current.isFile())return false;
            File[] files=dir.listFiles();if(files==null)return false;
            for(File f:files)if(!f.getName().equals("game.dat")&&!read(f).contains("level"))return false;
            return true;
        }catch(Exception e){return false;}
    }
    public static String install(File stage) throws IOException {
        int copied=0,invalid=0,full=0;
        File[] dirs=stage.listFiles();
        if(dirs==null)throw new IOException("Архив не прочитан.");
        Arrays.sort(dirs,Comparator.comparing(File::getName));
        for(File d:dirs){
            if(!d.isDirectory()||!valid(d)){invalid++;continue;}
            int slot=-1;
            for(int i=1;i<=GamesInProgress.MAX_SLOTS;i++){
                File target=FileUtils.getFileHandle(GamesInProgress.gameFolder(i)).file();
                if(!target.exists() || (target.isDirectory() && new File(target,"game.dat").length()<=1)){slot=i;break;}
            }
            if(slot<0){full++;continue;}
            File target=FileUtils.getFileHandle(GamesInProgress.gameFolder(slot)).file();
            File old=null;
            if(target.exists()){
                old=new File(target.getParentFile(),"run-transfer-old-"+UUID.randomUUID());
                if(!target.renameTo(old))throw new IOException("Не удалось сохранить старую папку.");
            }
            if(!d.renameTo(target)){
                if(old!=null)old.renameTo(target);
                throw new IOException("Ошибка переноса. Уже скопировано: "+copied);
            }
            GamesInProgress.setUnknown(slot);copied++;
        }
        return "Скопировано прохождений: "+copied+"\nНекорректных/несовместимых: "+invalid+"\nНе хватило свободных слотов: "+full+(copied==0?"\nСуществующие файлы не изменены.":"\nОткройте список прохождений.");
    }
    public static int exportRuns(OutputStream stream) throws IOException {
        int runs=0;long total=0;
        try(ZipOutputStream zip=new ZipOutputStream(new BufferedOutputStream(stream))){
            for(int i=1;i<=GamesInProgress.MAX_SLOTS;i++){
                File d=FileUtils.getFileHandle(GamesInProgress.gameFolder(i)).file();
                if(!valid(d))continue;
                File[] files=d.listFiles();if(files==null)continue;
                for(File f:files){
                    if(!f.isFile()||!f.getName().matches(FILE_PATTERN))continue;
                    zip.putNextEntry(new ZipEntry(d.getName()+"/"+f.getName()));
                    try(InputStream in=new FileInputStream(f)){total+=copy(in,zip,-1,Math.min(FILE_LIMIT,TOTAL_LIMIT-total));}
                    zip.closeEntry();
                }
                runs++;
            }
        }
        return runs;
    }
}
