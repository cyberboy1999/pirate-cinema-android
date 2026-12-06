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
public class TorrentImportTest {
    private WebView web;
    private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
    private String js(String source)throws Exception{var latch=new CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue(latch.await(10,TimeUnit.SECONDS));return result[0];}
    private void until(String expression)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+15000;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("UI condition: "+expression+"; page="+js("document.body.innerText.slice(-1200)"));}
    @Test public void torrentFileImportWaitsForPlaybackSelection()throws Exception{
        org.junit.Assume.assumeTrue("Explicit signed-main import probe","true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget")));
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertEquals("com.piratecinema.app",context.getPackageName());
        Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);
        until("Boolean(document.querySelector('nav'))");
        js("[...document.querySelectorAll('button')].find(b=>['Начать','Get started'].includes(b.textContent.trim()))?.click();[...document.querySelectorAll('nav button')].find(b=>['Главная','Home'].includes(b.textContent.trim())).click();true");
        String name="owned-paused-qa.mp4";
        byte[] prefix=("d4:infod6:lengthi1e4:name"+name.length()+":"+name+"12:piece lengthi16384e6:pieces20:").getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        var encoded=new java.io.ByteArrayOutputStream();encoded.write(prefix);encoded.write(java.security.MessageDigest.getInstance("SHA-1").digest(new byte[]{97}));encoded.write(new byte[]{101,101});byte[] torrent=encoded.toByteArray();
        byte[] digest=java.security.MessageDigest.getInstance("SHA-1").digest(java.util.Arrays.copyOfRange(torrent,7,torrent.length-1));StringBuilder hash=new StringBuilder();for(byte b:digest)hash.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
        String base="http://127.0.0.1:3030/torrents/"+hash;
        Throwable failure=null;
        try{
            js("[...document.querySelectorAll('button')].find(b=>b.textContent.trim()==='Magnet').click();true");until("Boolean(document.querySelector('input[type=file][accept*=torrent]'))");
            String payload=android.util.Base64.encodeToString(torrent,android.util.Base64.NO_WRAP);
            js("(()=>{const input=document.querySelector('input[type=file][accept*=torrent]');const transfer=new DataTransfer();transfer.items.add(new File([Uint8Array.from(atob('"+payload+"'),c=>c.charCodeAt(0))],'owned-paused-qa.torrent',{type:'application/x-bittorrent'}));input.files=transfer.files;input.dispatchEvent(new Event('change',{bubbles:true}));return true})()");
            until("!document.querySelector('input[type=file][accept*=torrent]')");
            js("[...document.querySelectorAll('nav button')].find(b=>['Медиатека','Library'].includes(b.textContent.trim())).click();true");
            until("[...document.querySelectorAll('button strong')].some(b=>b.textContent.includes('owned-paused-qa'))");
            org.json.JSONObject stats=null;long end=android.os.SystemClock.elapsedRealtime()+10000;
            while(android.os.SystemClock.elapsedRealtime()<end){stats=new org.json.JSONObject(request(base+"/stats/v1","GET"));if(!stats.optString("state").equals("initializing"))break;Thread.sleep(100);}
            assertNotNull(stats);assertEquals("Metadata import must wait for file selection","paused",stats.getString("state"));assertEquals(0,stats.getLong("progress_bytes"));
            System.out.println("PASS UI torrent import paused with zero payload: "+hash);
        }catch(Exception|AssertionError error){failure=error;throw error;}
        finally{try{if(request("http://127.0.0.1:3030/torrents","GET").contains(hash.toString()))request(base+"/delete","POST");}catch(Exception cleanup){if(failure!=null)failure.addSuppressed(cleanup);else throw cleanup;}}
    }
    private static String request(String url,String method)throws Exception{
        var connection=(java.net.HttpURLConnection)new java.net.URL(url).openConnection();
        try{connection.setRequestMethod(method);connection.setConnectTimeout(5000);connection.setReadTimeout(5000);int status=connection.getResponseCode();if(status==404&&method.equals("POST")&&url.endsWith("/delete"))return "";if(status!=200)throw new java.io.IOException("Owned probe HTTP "+status);try(var input=connection.getInputStream();var output=new java.io.ByteArrayOutputStream()){byte[] bytes=new byte[4096];int count;while((count=input.read(bytes))!=-1)output.write(bytes,0,count);return new String(output.toByteArray(),java.nio.charset.StandardCharsets.UTF_8);}}
        finally{connection.disconnect();}
    }
}
