package com.shatteredpixel.shatteredpixeldungeon.extended;
import java.io.*;
import java.nio.file.Files;
import java.util.zip.*;
public class RunTransferTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    private static byte[] zip(String... paths)throws IOException{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(ZipOutputStream out=new ZipOutputStream(bytes)){
            for(String s:paths){out.putNextEntry(new ZipEntry(s));out.write(new byte[]{1,2,3});out.closeEntry();}
        }
        return bytes.toByteArray();
    }
    private static void field(byte[] h,int at,String s)throws IOException{
        byte[] b=s.getBytes("UTF-8");System.arraycopy(b,0,h,at,b.length);
    }
    private static byte[] tar()throws IOException{
        byte[] h=new byte[512];field(h,0,"game2/game.dat");field(h,124,"00000000003");h[156]='0';
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        out.write(h);out.write(new byte[]{4,5,6});out.write(new byte[509]);out.write(new byte[1024]);
        return out.toByteArray();
    }
    public static void main(String[] args)throws Exception{
        File root=Files.createTempDirectory("run-transfer-test").toFile();
        try{
            File z=new File(root,"zip");check(z.mkdir());
            RunTransfer.extractZip(new ByteArrayInputStream(zip("game1/game.dat","game1/depth3.dat","../outside.dat","game1/../../outside.dat","game1/unknown.dat")),z);
            check(new File(z,"game1/game.dat").length()==3);
            check(new File(z,"game1/depth3.dat").length()==3);
            check(!new File(root,"outside.dat").exists());
            check(!new File(z,"game1/unknown.dat").exists());
            File t=new File(root,"tar");check(t.mkdir());
            RunTransfer.extractTar(new ByteArrayInputStream(tar()),t);
            check(new File(t,"game2/game.dat").length()==3);
            File bad=new File(root,"bad");check(bad.mkdir());
            boolean rejected=false;
            try{RunTransfer.extractTar(new ByteArrayInputStream(new byte[128]),bad);}catch(IOException e){rejected=true;}
            check(rejected);
            System.out.println("PASS: run archive extraction, path allowlist, TAR and truncated archive");
        }finally{RunTransfer.discard(root);}
    }
}
