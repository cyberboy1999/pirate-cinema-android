package com.piratecinema.app;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class EngineExitTest {
    private WebView web;
    private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
    private String js(String source)throws Exception{var latch=new CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue(latch.await(10,TimeUnit.SECONDS));return result[0];}
    private void until(String expression)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+15000;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("UI condition: "+expression);}
    @Test public void rootBackStopsEngineAndClearsPayload()throws Exception{
        org.junit.Assume.assumeTrue("Explicit signed-main exit probe","true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget")));
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertEquals("com.piratecinema.app",context.getPackageName());
        Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);
        until("Boolean(document.querySelector('nav'))");
        js("[...document.querySelectorAll('button')].find(b=>['Начать','Get started'].includes(b.textContent.trim()))?.click();[...document.querySelectorAll('nav button')].find(b=>['Главная','Home'].includes(b.textContent.trim())).click();true");
        long startupDeadline=android.os.SystemClock.elapsedRealtime()+20000;boolean engineReady=false;
        while(android.os.SystemClock.elapsedRealtime()<startupDeadline){var startup=(java.net.HttpURLConnection)new java.net.URL("http://127.0.0.1:3030/torrents").openConnection();try{startup.setConnectTimeout(500);startup.setReadTimeout(500);engineReady=startup.getResponseCode()==200;}catch(java.io.IOException ignored){}finally{startup.disconnect();}if(engineReady)break;Thread.sleep(100);}
        assertTrue("Engine did not finish starting",engineReady);
        var cache=new java.io.File(context.getCacheDir(),"librqbit-stream");assertTrue(cache.isDirectory()||cache.mkdirs());
        var marker=new java.io.File(cache,"owned-exit-probe.tmp");try(var out=new java.io.FileOutputStream(marker)){out.write(new byte[4096]);}
        var definitions=new java.io.File(context.getFilesDir(),"librqbit");assertTrue(definitions.isDirectory());
        instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
        long deadline=android.os.SystemClock.elapsedRealtime()+15000;
        while(android.os.SystemClock.elapsedRealtime()<deadline&&(!activity.isDestroyed()||cache.exists()))Thread.sleep(100);
        assertTrue("Root Back must finish the activity",activity.isDestroyed());
        assertFalse("Closing main must release payload cache",cache.exists());assertTrue("Torrent metadata must survive",definitions.isDirectory());
        boolean serverAlive=false;var probe=(java.net.HttpURLConnection)new java.net.URL("http://127.0.0.1:3030/torrents").openConnection();
        try{probe.setConnectTimeout(500);probe.setReadTimeout(500);serverAlive=probe.getResponseCode()==200;}catch(java.io.IOException expected){}finally{probe.disconnect();}
        assertFalse("Engine must stop when leaving the app",serverAlive);
    }
}
