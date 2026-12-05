package com.piratecinema.app;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import android.content.Intent;
import androidx.core.content.ContextCompat;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

@CapacitorPlugin(name = "Librqbit")
public class LibrqbitPlugin extends Plugin {
    private static android.content.Context cacheContext;
    private static boolean sessionActive;
    private static final String URL = "http://127.0.0.1:3030";
    private static final ExecutorService lifecycle=Executors.newSingleThreadExecutor();

    static {
        System.loadLibrary("pirate_cinema_librqbit");
    }

    private static native boolean nativeStart(String dataDirectory,String cacheDirectory);
    private static native boolean nativeStop();

    @PluginMethod
    public void initialize(PluginCall call) {
        cacheContext=getContext().getApplicationContext();
        ContextCompat.startForegroundService(getContext(),new Intent(getContext(),TorrentService.class));
        lifecycle.execute(() -> {
            try {
                if(!sessionActive)clearStreamCache(cacheContext);
                nativeStart(getContext().getFilesDir().getAbsolutePath() + "/librqbit",getContext().getCacheDir().getAbsolutePath() + "/librqbit-stream");
                sessionActive=true;
                JSObject result = new JSObject();
                result.put("url", URL);
                result.put("version", "librqbit 9.0.1");
                call.resolve(result);
            } catch (Throwable error) {
                // Deliver stop after onCreate has fulfilled the foreground-service contract.
                getContext().startService(new Intent(getContext(),TorrentService.class).setAction("stop"));
                android.util.Log.e("Librqbit", "Engine initialization failed", error);
                call.reject("Не удалось запустить librqbit", error.toString());
            }
        });
    }

    @PluginMethod
    public void shutdown(PluginCall call) {
        getContext().stopService(new Intent(getContext(),TorrentService.class));
        lifecycle.execute(() -> {
            try {
                nativeStop();sessionActive=false;if(cacheContext!=null)clearStreamCache(cacheContext);
                call.resolve();
            } catch (Throwable error) {
                call.reject("Не удалось остановить librqbit", error.toString());
            }
        });
    }

    static void stopOwnedEngine(){lifecycle.execute(()->{try{nativeStop();sessionActive=false;if(cacheContext!=null)clearStreamCache(cacheContext);}catch(Throwable error){android.util.Log.e("Librqbit","Shutdown failed",error);}});}

    static void clearStreamCache(android.content.Context context)throws java.io.IOException{
        java.io.File root=new java.io.File(context.getCacheDir(),"librqbit-stream");
        String expected=context.getCacheDir().getCanonicalPath()+java.io.File.separator+"librqbit-stream";
        if(!root.getCanonicalPath().equals(expected))throw new java.io.IOException("Unexpected stream cache path");
        removeCached(root,expected);
        TorrentService.allocatedBytes=0;TorrentService.storageWarning="";
    }
    private static void removeCached(java.io.File file,String root)throws java.io.IOException{
        String canonical=file.getCanonicalPath();
        if(!canonical.equals(root)&&!canonical.startsWith(root+java.io.File.separator))throw new java.io.IOException("Cache path escapes its root");
        java.io.File[] children=file.listFiles();if(children!=null)for(var child:children)removeCached(child,root);
        if(file.exists()&&!file.delete())throw new java.io.IOException("Cannot remove stream cache entry");
    }

    @PluginMethod public void storage(PluginCall call){
        Integer quota=call.getInt("quotaGiB");
        if(quota!=null){if(quota<1||quota>128){call.reject("Лимит должен быть от 1 до 128 ГБ");return;}getContext().getSharedPreferences("engine",0).edit().putInt("quotaGiB",quota).apply();}
        JSObject result=new JSObject();result.put("quotaGiB",getContext().getSharedPreferences("engine",0).getInt("quotaGiB",1));result.put("usedBytes",TorrentService.allocatedBytes);result.put("availableBytes",TorrentService.availableBytes);result.put("warning",TorrentService.storageWarning);call.resolve(result);
    }
}
