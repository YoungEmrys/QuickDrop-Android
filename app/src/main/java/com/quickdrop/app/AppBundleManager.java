package com.quickdrop.app;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Discovers launchable apps and exports their installed APK set as one QuickDrop bundle. */
public final class AppBundleManager {
    public static final class AppEntry {
        public final String label, packageName, version;
        public final long versionCode;
        public final android.graphics.drawable.Drawable icon;
        public final ApplicationInfo info;
        AppEntry(String l, String p, String v, long vc, android.graphics.drawable.Drawable i, ApplicationInfo a) {
            label=l; packageName=p; version=v; versionCode=vc; icon=i; info=a;
        }
        @Override public String toString() { return label + "  ·  " + version; }
    }
    private AppBundleManager() {}
    public static List<AppEntry> list(Context c) {
        PackageManager pm=c.getPackageManager();
        IntentQuery query = new IntentQuery();
        List<android.content.pm.ResolveInfo> launchables = pm.queryIntentActivities(query.intent(), 0);
        ArrayList<AppEntry> out=new ArrayList<>();
        for (android.content.pm.ResolveInfo ri:launchables) {
            ApplicationInfo ai=ri.activityInfo.applicationInfo;
            if (c.getPackageName().equals(ai.packageName)) continue;
            try {
                PackageInfo pi=pm.getPackageInfo(ai.packageName, 0);
                String version=pi.versionName==null?"Unknown":pi.versionName;
                long vc=android.os.Build.VERSION.SDK_INT>=28?pi.getLongVersionCode():pi.versionCode;
                out.add(new AppEntry(String.valueOf(ri.loadLabel(pm)),ai.packageName,version,vc,ri.loadIcon(pm),ai));
            } catch(Exception ignored){}
        }
        Collections.sort(out, Comparator.comparing(a->a.label.toLowerCase(java.util.Locale.ROOT)));
        return out;
    }
    public static Uri exportBundle(Context c, AppEntry app) throws Exception {
        PackageInfo pi=c.getPackageManager().getPackageInfo(app.packageName, PackageManager.GET_META_DATA);
        File dir=new File(c.getCacheDir(),"app_shares"); if(!dir.exists()&&!dir.mkdirs()) throw new Exception("Could not create temporary app-share folder.");
        File bundle=new File(dir, safe(app.label)+"-"+app.version+".qdpkg");
        try(ZipOutputStream zip=new ZipOutputStream(new FileOutputStream(bundle))) {
            StringBuilder meta=new StringBuilder();
            meta.append("package=").append(app.packageName).append('\n').append("name=").append(app.label.replace('\n',' ')).append('\n').append("version=").append(app.version.replace('\n',' ')).append('\n');
            put(zip,"bundle.properties",meta.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            ArrayList<String> paths=new ArrayList<>();
            if(aiBase(pi)!=null) paths.add(aiBase(pi));
            if(pi.applicationInfo.splitSourceDirs!=null) Collections.addAll(paths,pi.applicationInfo.splitSourceDirs);
            if(paths.isEmpty()) throw new Exception("Android did not expose the installed APK files.");
            for(int i=0;i<paths.size();i++) {
                File src=new File(paths.get(i)); String name=i==0?"base.apk":"split-"+i+".apk";
                zip.putNextEntry(new ZipEntry("apks/"+name));
                try(InputStream in=new java.io.FileInputStream(src)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)zip.write(b,0,n);}
                zip.closeEntry();
            }
        }
        return FileProvider.getUriForFile(c,c.getPackageName()+".files",bundle);
    }
    private static String aiBase(PackageInfo p){return p.applicationInfo.sourceDir;}
    private static void put(ZipOutputStream z,String n,byte[] b)throws Exception{z.putNextEntry(new ZipEntry(n));z.write(b);z.closeEntry();}
    private static String safe(String s){return (s==null?"application":s).replaceAll("[^A-Za-z0-9._-]","_");}
    private static final class IntentQuery { android.content.Intent intent(){return new android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(android.content.Intent.CATEGORY_LAUNCHER);} }
}
