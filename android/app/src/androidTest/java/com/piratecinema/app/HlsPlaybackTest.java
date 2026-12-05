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
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import static org.junit.Assert.*;

/** Owned HLS fixture through the real DesktopPlayer customType/settings implementation. */
@RunWith(AndroidJUnit4.class)
public class HlsPlaybackTest {
    private WebView web;
    private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
    private String js(String source)throws Exception{var latch=new CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue(latch.await(10,TimeUnit.SECONDS));return result[0];}
    private void until(String expression)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+30000;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("HLS condition: "+expression+"; diagnostics="+js("JSON.stringify({error:window.qaHlsError,hasHls:!!window.qaHls,body:document.body.innerText.slice(-2500),supported:window.Hls?.isSupported(),video:document.querySelector('video')?.readyState,src:document.querySelector('video')?.currentSrc,alerts:[...document.querySelectorAll('[role=alert]')].map(e=>e.textContent)})"));}
    private void select(String label)throws Exception{js("[...document.querySelectorAll('.art-setting-item')].find(e=>e.getBoundingClientRect().height>0&&e.textContent.includes("+org.json.JSONObject.quote(label)+"))?.click();true");}
    @Test public void actualHlsQualityAudioSubtitleControls()throws Exception{
        org.junit.Assume.assumeTrue("Explicit fixture/network test only","true".equals(InstrumentationRegistry.getArguments().getString("ownedHls")));
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertTrue(context.getPackageName().endsWith(".dev"));
        File directory=new File(context.getExternalFilesDir(null),"hls-fixture");assertTrue("Generate/push the owned fixture first",new File(directory,"master.m3u8").isFile());
        ServerSocket server=new ServerSocket(19090,8,InetAddress.getByName("127.0.0.1"));server.setSoTimeout(200);
        ExecutorService workers=Executors.newFixedThreadPool(4);
        Thread listener=new Thread(()->{while(!server.isClosed())try{var socket=server.accept();workers.submit(()->{try(var client=socket){
            client.setSoTimeout(5000);var input=new BufferedReader(new InputStreamReader(client.getInputStream(),java.nio.charset.StandardCharsets.US_ASCII));String request=input.readLine();if(request==null)return;
            for(String line;(line=input.readLine())!=null&&!line.isEmpty();){}
            System.out.println("OWNED HLS HTTP "+request);String name=URI.create(request.split(" ")[1]).getPath().substring(1);File file=new File(directory,name).getCanonicalFile();
            if(!file.getPath().startsWith(directory.getCanonicalPath()+File.separator)||!file.isFile()||file.length()>4*1024*1024)return;
            String type=name.endsWith("m3u8")?"application/vnd.apple.mpegurl":name.endsWith("vtt")?"text/vtt":"video/mp2t";
            var output=client.getOutputStream();output.write(("HTTP/1.1 200 OK\r\nContent-Type: "+type+"\r\nAccess-Control-Allow-Origin: *\r\nContent-Length: "+file.length()+"\r\nConnection: close\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            try(var source=new FileInputStream(file)){byte[] buffer=new byte[8192];int count;while((count=source.read(buffer))!=-1)output.write(buffer,0,count);}
        }catch(Exception ignored){}});}catch(SocketTimeoutException ignored){}catch(Exception error){if(server.isClosed())return;}},"owned-hls-http");listener.setDaemon(true);listener.start();
        try{
            Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);until("Boolean(document.querySelector('nav'))");
            // Instrumentation restarts the QA engine; restore the owned peer explicitly.
            String base="http://127.0.0.1:3030/torrents/f4daa394e7d2d51f9aaee95d3905f8b16c78da96";
            long engineDeadline=android.os.SystemClock.elapsedRealtime()+20000;boolean engineReady=false;
            while(android.os.SystemClock.elapsedRealtime()<engineDeadline){
                var probe=(HttpURLConnection)new URL("http://127.0.0.1:3030/torrents").openConnection();
                try{probe.setConnectTimeout(500);probe.setReadTimeout(500);if(probe.getResponseCode()==200){engineReady=true;break;}}catch(IOException ignored){}finally{probe.disconnect();}
                Thread.sleep(200);
            }
            assertTrue("QA engine did not start",engineReady);
            for(String endpoint:new String[]{"start","add_peers"}){
                var connection=(HttpURLConnection)new URL(base+"/"+endpoint).openConnection();
                try{connection.setRequestMethod("POST");connection.setConnectTimeout(5000);connection.setReadTimeout(5000);connection.setDoOutput(true);
                    try(var out=connection.getOutputStream()){out.write((endpoint.equals("add_peers")?"127.0.0.1:16081":"").getBytes(java.nio.charset.StandardCharsets.US_ASCII));}
                    assertTrue("Owned torrent preparation HTTP "+connection.getResponseCode(),connection.getResponseCode()<500);
                }finally{connection.disconnect();}
            }
            var prefill=(HttpURLConnection)new URL(base+"/stream/0/owned-large-fixture.mp4").openConnection();
            try{prefill.setRequestProperty("Range","bytes=0-65535");prefill.setReadTimeout(20000);try(var input=prefill.getInputStream()){byte[] buffer=new byte[8192];int count,total=0;while((count=input.read(buffer))!=-1)total+=count;assertEquals(65536,total);}}finally{prefill.disconnect();}
            // Replace only the test media URL, preserving production HLS decoding and menu code.
            js("Object.defineProperty(window,'Artplayer',{configurable:true,set(value){window.qaArtClass=value},get(){return window.qaArtClass&&new Proxy(window.qaArtClass,{construct(target,args){return Reflect.construct(target,[{...args[0],url:'http://127.0.0.1:19090/master.m3u8',type:'m3u8',muted:true}],target)}})}});Object.defineProperty(window,'Hls',{configurable:true,set(value){window.qaHlsClass=value},get(){return window.qaHlsClass&&new Proxy(window.qaHlsClass,{construct(target,args){window.qaHls=Reflect.construct(target,args,target);window.qaHls.on(target.Events.ERROR,(_,data)=>window.qaHlsError={details:data.details,fatal:data.fatal,reason:data.reason});return window.qaHls}})}});[...document.querySelectorAll('nav button')].find(b=>b.textContent.trim()==='Медиатека').click();true");
            until("[...document.querySelectorAll('button strong')].some(b=>b.textContent.includes('owned-large-fixture'))");
            js("[...document.querySelectorAll('button')].find(b=>b.querySelector('strong')&&b.textContent.includes('owned-large-fixture')).click();true");
            until("Boolean([...document.querySelectorAll('button')].find(b=>['Воспроизвести','Сначала'].includes(b.textContent.trim())))");
            js("[...document.querySelectorAll('button')].find(b=>['Воспроизвести','Сначала'].includes(b.textContent.trim())).click();true");
            until("Boolean(window.qaHls&&document.querySelector('video')?.videoWidth>0&&document.querySelector('video').currentTime>1)");
            assertEquals("2",js("window.qaHls.levels.length"));assertEquals("2",js("window.qaHls.audioTracks.length"));assertEquals("1",js("window.qaHls.subtitleTracks.length"));
            js("document.querySelector('video').loop=true;document.querySelector('.desktop-player-surface').__art.setting.show=true;true");select("Качество");select("480p");
            until("window.qaHls.currentLevel>=0&&window.qaHls.levels[window.qaHls.currentLevel].height===480");
            js("document.querySelector('.desktop-player-surface').__art.setting.show=false;document.querySelector('.desktop-player-surface').__art.setting.show=true;true");select("Звуковая дорожка");select("Russian owned");until("window.qaHls.audioTrack===1");
            js("document.querySelector('.desktop-player-surface').__art.setting.show=false;document.querySelector('.desktop-player-surface').__art.setting.show=true;true");select("Субтитры");select("English captions");until("window.qaHls.subtitleTrack===0&&window.qaHls.subtitleDisplay");
            System.out.println("PASS owned HLS: decoded video, 2 qualities, 2 audio tracks, subtitle selection through gear");
        }finally{server.close();workers.shutdownNow();listener.join(1000);}
    }
}
