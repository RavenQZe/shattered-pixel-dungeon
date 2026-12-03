// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.extended;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.utils.FileUtils;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public final class HumanizedArt {
    private HumanizedArt(){}
    public static final String PACK="humanized-art.zip";
    private static final String BUNDLED="humanized-art.zip";
    private static final int LIMIT=32*1024*1024, PNG_LIMIT=2*1024*1024;
    private static final String[] NAMES={"Rat","Snake","Gnoll","Swarm","Crab","Slime","Skeleton","Thief","DM100","Guard","Necromancer","Bat","Brute","RedShaman","BlueShaman","PurpleShaman","Spinner","DM200","Ghoul","FireElemental","FrostElemental","ShockElemental","Warlock","Monk","Golem","RipperDemon","DemonSpawner","Succubus","Eye","Scorpio","Albino","GnollExile","HermitCrab","CausticSlime","Bandit","SpectralNecromancer","ArmoredBrute","DM201","ChaosElemental","Senior","Acidic","TormentedSpirit","PhantomPiranha","CrystalMimic","ArmoredStatue","Wraith","Piranha","Mimic","GoldenMimic","EbonyMimic","Statue","Guardian"};
    private static Pixmap atlasKey;
    private static File file(){return FileUtils.getFileHandle(PACK).file();}
    public static boolean available(){return file().isFile()||Gdx.files.internal(BUNDLED).exists();}
    public static boolean supported(Class<?> type){return index(type)>=0;}
    private static int index(Class<?> type){
        String n=type.getSimpleName();
        for(int i=0;i<NAMES.length;i++)if(NAMES[i].equals(n))return i;
        return -1;
    }
    private static byte[] read(InputStream in,int max)throws IOException{
        ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;
        while((n=in.read(b))!=-1){if(out.size()+n>max)throw new IOException("Слишком большой файл.");out.write(b,0,n);}
        return out.toByteArray();
    }
    private static byte[] entry(String name)throws IOException{
        if(file().isFile()){
            try(ZipFile zip=new ZipFile(file())){
                ZipEntry e=zip.getEntry(name);if(e==null)throw new IOException("Нет изображения.");
                try(InputStream in=zip.getInputStream(e)){return read(in,PNG_LIMIT);}
            }
        }
        try(ZipInputStream zip=new ZipInputStream(Gdx.files.internal(BUNDLED).read())){
            ZipEntry e;while((e=zip.getNextEntry())!=null){if(name.equals(e.getName()))return read(zip,PNG_LIMIT);zip.closeEntry();}
        }
        throw new IOException("Нет изображения.");
    }
    private static Pixmap decode(String name)throws IOException{
        byte[] b=entry(name);return new Pixmap(b,0,b.length);
    }
    public static Image thumb(Class<?> type){
        int i=index(type);if(i<0||!available())return null;
        try{
            if(atlasKey==null||!TextureCache.contains(atlasKey)){atlasKey=decode("thumbs.png");TextureCache.get(atlasKey);}
            Image img=new Image(TextureCache.get(atlasKey));
            img.frame((i%8)*64,(i/8)*96,64,96);
            return img;
        }catch(Exception e){return null;}
    }
    public static Pixmap full(Class<?> type){
        int i=index(type);if(i<0||!available())return null;
        try{return decode(NAMES[i]+".png");}catch(Exception e){return null;}
    }
    public static void invalidate(){
        if(atlasKey!=null&&TextureCache.contains(atlasKey))TextureCache.remove(atlasKey);
        atlasKey=null;
    }
    // Validate the complete archive before replacing the previous one. No arbitrary extraction.
    public static void install(InputStream in)throws IOException{
        File dest=file();File tmp=new File(dest.getParentFile(),PACK+".tmp");
        try{
            try(InputStream source=in;OutputStream out=new FileOutputStream(tmp)){
                byte[] b=new byte[8192];int n,total=0;
                while((n=source.read(b))!=-1){total+=n;if(total>LIMIT)throw new IOException("Архив слишком большой.");out.write(b,0,n);}
            }
            Set<String> expected=new HashSet<>();for(String n:NAMES)expected.add(n+".png");expected.add("thumbs.png");
            try(ZipFile zip=new ZipFile(tmp)){
                Enumeration<? extends ZipEntry> it=zip.entries();
                while(it.hasMoreElements()){
                    ZipEntry e=it.nextElement();
                    if(e.isDirectory()||!expected.remove(e.getName())||e.getSize()>PNG_LIMIT)throw new IOException("Неверное содержимое архива.");
                    byte[] b;try(InputStream image=zip.getInputStream(e)){b=read(image,PNG_LIMIT);}
                    if(b.length<24||b[0]!=(byte)137||b[1]!=80||b[2]!=78||b[3]!=71||b[12]!=73||b[13]!=72||b[14]!=68||b[15]!=82)throw new IOException("Неверное изображение.");
                    int w=number(b,16),h=number(b,20);
                    if(e.getName().equals("thumbs.png")?(w!=512||h!=672):(w!=768||h!=1152))throw new IOException("Неверный размер изображения.");
                }
            }
            if(!expected.isEmpty())throw new IOException("Не хватает изображений: "+expected.size());
            if(!tmp.renameTo(dest))throw new IOException("Не удалось сохранить архив.");
        }finally{if(tmp.exists())tmp.delete();}
    }
    private static int number(byte[] b,int i){return (b[i]&255)<<24|(b[i+1]&255)<<16|(b[i+2]&255)<<8|(b[i+3]&255);}
}
