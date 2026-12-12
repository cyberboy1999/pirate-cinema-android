package com.piratecinema.app;

import android.app.Activity;
import android.content.Intent;
import android.os.SystemClock;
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

/** Real UI + real public Sintel torrent in the isolated QA profile. */
@RunWith(AndroidJUnit4.class)
public class DesktopPlayerUiTest {
    private WebView web;
    private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
    private String js(String source)throws Exception{var latch=new CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue("JavaScript callback timed out",latch.await(10,TimeUnit.SECONDS));return result[0];}
    private void until(String expression,long timeout)throws Exception{long end=SystemClock.elapsedRealtime()+timeout;while(SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(250);}fail("UI condition timed out: "+expression+"; last="+js(expression));}
    @Test public void actualTorrentArtPlayerDecodesSeeksAndExitsFullscreen()throws Exception{
        org.junit.Assume.assumeTrue("Explicit real torrent test only","true".equals(InstrumentationRegistry.getArguments().getString("realTorrent")));
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertTrue(context.getPackageName().endsWith(".dev")||("true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget"))&&context.getPackageName().equals("com.piratecinema.app")));
        Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);
        until("Boolean(document.querySelector('main'))",20000);
        js("localStorage.setItem('pirate-cinema-mobile-language','ru');[...document.querySelectorAll('button')].find(b=>b.textContent.trim()==='Начать')?.click();[...document.querySelectorAll('nav button')].find(b=>b.textContent.trim()==='Медиатека')?.click();true");
        until("[...document.querySelectorAll('button strong')].some(b=>/Sintel/i.test(b.textContent))",20000);
        js("[...document.querySelectorAll('button')].find(b=>b.querySelector('strong')&&/Sintel/i.test(b.textContent)).click();true");
        until("[...document.querySelectorAll('button')].some(b=>['Воспроизвести','Сначала'].includes(b.textContent.trim()))",20000);
        js("[...document.querySelectorAll('button')].find(b=>['Воспроизвести','Сначала'].includes(b.textContent.trim())).click();true");
        until("Boolean(document.querySelector('.desktop-player-surface')?.__art)",45000);
        until("(()=>{const v=document.querySelector('video');return Boolean(v&&v.videoWidth>0&&v.currentTime>2&&!v.paused)})()",90000);
        System.out.println("ART actual torrent dimensions/time: "+js("(()=>{const v=document.querySelector('video');return [v.videoWidth,v.videoHeight,v.currentTime]})()"));
        if("true".equals(InstrumentationRegistry.getArguments().getString("networkProbe"))){
            boolean physicalNetwork="true".equals(InstrumentationRegistry.getArguments().getString("physicalNetworkProbe"));
            assertTrue("Network switching needs explicit USB physical opt-in or emulator",physicalNetwork||android.os.Build.MODEL.contains("sdk_gphone"));
            var connectivity=context.getSystemService(android.net.ConnectivityManager.class);
            var capabilities=connectivity.getNetworkCapabilities(connectivity.getActiveNetwork());
            assertNotNull(capabilities);assertTrue("Expected initial Wi-Fi",capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI));
            boolean dataEnabled=android.provider.Settings.Global.getInt(context.getContentResolver(),"mobile_data",1)!=0;
            try{
                try(var command=new android.os.ParcelFileDescriptor.AutoCloseInputStream(instrumentation.getUiAutomation().executeShellCommand("svc wifi disable"))){command.readAllBytes();}
                long handoffEnd=SystemClock.elapsedRealtime()+15000;
                while(SystemClock.elapsedRealtime()<handoffEnd){var current=connectivity.getNetworkCapabilities(connectivity.getActiveNetwork());if(current==null||!current.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI))break;Thread.sleep(150);}
                if(physicalNetwork){
                    long mobileEnd=SystemClock.elapsedRealtime()+60000;
                    android.net.Network mobile=null;
                    while(SystemClock.elapsedRealtime()<mobileEnd){var candidate=connectivity.getActiveNetwork();var caps=connectivity.getNetworkCapabilities(candidate);if(caps!=null&&caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR)&&caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)&&caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED)){mobile=candidate;break;}Thread.sleep(150);}
                    assertNotNull("Physical cellular default network unavailable",mobile);
                    for(int dnsAttempt=0;dnsAttempt<5;dnsAttempt++){
                        var request=(java.net.HttpURLConnection)mobile.openConnection(new java.net.URL("https://api.github.com/zen"));request.setUseCaches(false);request.setConnectTimeout(15000);request.setReadTimeout(15000);
                        try{assertEquals("Bound cellular HTTPS request",200,request.getResponseCode());try(var input=request.getInputStream()){assertTrue(input.read()!=-1);}break;}
                        catch(java.net.UnknownHostException notReady){System.out.println("CELL_DNS_NOT_READY attempt="+dnsAttempt);if(dnsAttempt==4)throw notReady;Thread.sleep(1500);}
                        finally{request.disconnect();}
                    }
                    js("window.qaMobilePosition=document.querySelector('video').currentTime;true");
                    until("document.querySelector('video').currentTime>qaMobilePosition+2&&!document.querySelector('video').paused",30000);
                    System.out.println("PASS physical Wi-Fi to cellular: bound HTTPS200 and advancing playback (media may be buffered)");
                }
                System.out.println("Wi-Fi disabled; fallback network="+connectivity.getActiveNetwork());
                try(var command=new android.os.ParcelFileDescriptor.AutoCloseInputStream(instrumentation.getUiAutomation().executeShellCommand("svc data disable"))){command.readAllBytes();}
                long deadline=SystemClock.elapsedRealtime()+15000;
                while(connectivity.getActiveNetwork()!=null&&SystemClock.elapsedRealtime()<deadline)Thread.sleep(150);
                assertNull("Device must actually lose its default network",connectivity.getActiveNetwork());
                Thread.sleep(10000);
                assertEquals("Offline playback screen must remain mounted","true",js("Boolean(document.querySelector('.desktop-player-surface'))"));
            }finally{
                try(var command=new android.os.ParcelFileDescriptor.AutoCloseInputStream(instrumentation.getUiAutomation().executeShellCommand(dataEnabled?"svc data enable":"svc data disable"))){command.readAllBytes();}
                try(var command=new android.os.ParcelFileDescriptor.AutoCloseInputStream(instrumentation.getUiAutomation().executeShellCommand("svc wifi enable"))){command.readAllBytes();}
            }
            long deadline=SystemClock.elapsedRealtime()+30000;
            while(connectivity.getActiveNetwork()==null&&SystemClock.elapsedRealtime()<deadline)Thread.sleep(150);
            assertNotNull("Device network must recover",connectivity.getActiveNetwork());
            if(physicalNetwork){
                long wifiEnd=SystemClock.elapsedRealtime()+45000;boolean wifi=false;
                while(SystemClock.elapsedRealtime()<wifiEnd){var caps=connectivity.getNetworkCapabilities(connectivity.getActiveNetwork());if(caps!=null&&caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)){wifi=true;break;}Thread.sleep(150);}
                assertTrue("Default network must return to Wi-Fi",wifi);
            }
            js("document.querySelector('.desktop-player [role=alert] button')?.click();document.querySelector('video')?.play();true");
            until("document.querySelector('video')?.videoWidth>0&&!document.querySelector('video').paused&&!document.querySelector('video').error",60000);
            js("window.qaNetworkPosition=document.querySelector('video').currentTime;true");
            until("document.querySelector('video').currentTime>qaNetworkPosition+2",30000);
            System.out.println("PASS actual device network loss/recovery; cached data may mask rebuffering");
        }
        js("document.querySelector('video').pause();true");assertEquals("true",js("document.querySelector('video').paused"));
        js("document.querySelector('video').currentTime=120;document.querySelector('video').play();true");
        until("document.querySelector('video').currentTime>121&&!document.querySelector('video').seeking",60000);
        js("document.querySelector('video').currentTime=30;true");
        until("document.querySelector('video').currentTime>31&&document.querySelector('video').currentTime<60&&!document.querySelector('video').seeking",60000);
        js("document.querySelector('.desktop-player-surface').__art.setting.show=true;true");
        for(String label:new String[]{"Серия / файл","Качество","Звуковая дорожка","Субтитры"})assertEquals(label,"true",js("document.querySelector('.art-settings').textContent.includes('"+label+"')"));
        js("window.qaPlaybackEvents=[];const qaVideo=document.querySelector('video');const qaRecord=name=>{window.qaPlaybackEvents.push({name,at:performance.now(),time:qaVideo.currentTime,hidden:document.hidden,loop:qaVideo.loop,ended:qaVideo.ended,ready:qaVideo.readyState});if(window.qaPlaybackEvents.length>64)window.qaPlaybackEvents.shift()};for(const name of ['pause','play','ended','waiting','error','seeking','seeked'])qaVideo.addEventListener(name,()=>qaRecord(name));document.addEventListener('visibilitychange',()=>qaRecord('visibility'));true");
        if("true".equals(InstrumentationRegistry.getArguments().getString("endProbe"))){
            js("document.querySelector('video').loop=true;document.querySelector('video').currentTime=document.querySelector('video').duration-3;document.querySelector('video').play();true");
            until("document.querySelector('video').currentTime<10&&!document.querySelector('video').paused&&document.querySelector('video').readyState>=2",60000);
            System.out.println("END PROBE "+js("JSON.stringify({events:window.qaPlaybackEvents,paused:document.querySelector('video').paused,time:document.querySelector('video').currentTime,duration:document.querySelector('video').duration})"));
            assertEquals("Loop should resume at start","false",js("document.querySelector('video').paused"));
        }
        int soakSeconds=Integer.parseInt(InstrumentationRegistry.getArguments().getString("artSoakSeconds","0"));
        if(soakSeconds>0&&"true".equals(InstrumentationRegistry.getArguments().getString("artSoakFullscreen"))){
            js("document.querySelector('.desktop-player-surface').__art.setting.show=false;document.querySelector('.desktop-player-surface').__art.fullscreenWeb=true;true");
            until("document.querySelector('.desktop-player-surface').__art.fullscreenWeb",5000);
        }
        if(soakSeconds>0){
            try(var reset=new java.io.FileOutputStream(new java.io.File(context.getExternalFilesDir(null),"art-soak-trace.jsonl"))){reset.write(new byte[0]);}
            js("document.querySelector('video').loop=true;document.querySelector('video').muted=true;true");
            long began=SystemClock.elapsedRealtime(),end=began+soakSeconds*1000L,lastFramesAt=began,previousFrames=-1,peakPss=0;
            double previousPosition=-1,progress=0;
            while(SystemClock.elapsedRealtime()<end){
                String raw=js("(()=>{const v=document.querySelector('video');return {hidden:document.hidden,path:location.hash,events:window.qaPlaybackEvents||[],sample:v?[v.currentTime,v.duration,v.getVideoPlaybackQuality().totalVideoFrames,v.videoWidth,Boolean(v.error),v.paused]:null}})()");
                var trace=new org.json.JSONObject();trace.put("elapsedMs",SystemClock.elapsedRealtime()-began);trace.put("activityFinishing",activity.isFinishing());trace.put("activityDestroyed",activity.isDestroyed());trace.put("webSample",raw);
                try(var output=new java.io.FileOutputStream(new java.io.File(context.getExternalFilesDir(null),"art-soak-trace.jsonl"),true)){output.write((trace.toString()+"\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));output.getFD().sync();}
                assertFalse("WebView evaluation unavailable; native="+trace,"null".equals(raw));
                var state=new org.json.JSONObject(raw);
                assertFalse("Video element disappeared; state="+state,state.isNull("sample"));
                var sample=state.getJSONArray("sample");
                double time=sample.getDouble(0),duration=sample.getDouble(1);long frames=sample.getLong(2),now=SystemClock.elapsedRealtime();
                assertFalse("Web video error",sample.getBoolean(4));assertFalse("Unexpected pause; events="+js("JSON.stringify(window.qaPlaybackEvents)"),sample.getBoolean(5));assertTrue("No video dimensions",sample.getInt(3)>0);
                if(frames!=previousFrames)lastFramesAt=now;assertTrue("No decoded frames for 60s",now-lastFramesAt<60000);previousFrames=frames;
                if(previousPosition>=0)progress+=time>=previousPosition?time-previousPosition:Math.max(0,duration-previousPosition)+time;previousPosition=time;
                peakPss=Math.max(peakPss,android.os.Debug.getPss());assertTrue("App process PSS exceeds 512MiB",peakPss<512*1024);
                var cache=new java.io.File(context.getCacheDir(),"librqbit-stream");long allocated=TorrentService.allocated(cache,cache.getCanonicalPath()+java.io.File.separator);assertTrue("Payload exceeds bounded cache",allocated<=392L*1024*1024);
                System.out.println("ARTSOAK elapsedSec="+(now-began)/1000+" frames="+frames+" progressSec="+progress+" appPeakPssKiB="+peakPss+" allocatedBytes="+allocated);
                Thread.sleep(Math.min(30000,Math.max(1,end-SystemClock.elapsedRealtime())));
            }
            assertTrue("Actual timeline progress is too short",progress>=soakSeconds-60);System.out.println("PASS ArtPlayer soak seconds="+soakSeconds+" progressSec="+progress+" appPeakPssKiB="+peakPss);
        }
        js("window.qaBackTrace=[];for(const type of ['keydown','keyup'])window.addEventListener(type,event=>window.qaBackTrace.push({type,key:event.key,at:performance.now()}),true);window.addEventListener('popstate',()=>window.qaBackTrace.push({type:'popstate',hash:location.hash,at:performance.now()}));const qaHistoryBack=history.back;history.back=function(){window.qaBackTrace.push({type:'history.back',stack:new Error().stack});return qaHistoryBack.call(this)};const qaDispatch=document.dispatchEvent;document.dispatchEvent=function(event){if(event.type!=='pirateCinemaBack')return qaDispatch.call(this,event);const before=document.querySelector('.desktop-player-surface')?.__art;const row={beforeFullscreen:before?.fullscreenWeb,hash:location.hash,at:performance.now()};const result=qaDispatch.call(this,event);const after=document.querySelector('.desktop-player-surface')?.__art;window.qaBackTrace.push({...row,result,afterFullscreen:after?.fullscreenWeb,hasArt:!!after});return result};true");
        js("document.querySelector('.desktop-player-surface').__art.setting.show=false;document.querySelector('.desktop-player-surface').__art.fullscreenWeb=true;true");
        until("document.querySelector('.desktop-player-surface').__art.fullscreenWeb",5000);
        instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
        try{until("Boolean(document.querySelector('.desktop-player-surface')?.__art)&&!document.querySelector('.desktop-player-surface').__art.fullscreenWeb",5000);Thread.sleep(750);assertEquals("Fullscreen Back must keep the player open","true",js("Boolean(document.querySelector('.desktop-player-surface')?.__art)"));}
        finally{String snapshot=js("({trace:window.qaBackTrace,hasArt:!!document.querySelector('.desktop-player-surface')?.__art,fullscreen:document.querySelector('.desktop-player-surface')?.__art.fullscreenWeb,hash:location.hash,focused:document.hasFocus()})");try(var output=new java.io.FileOutputStream(new java.io.File(context.getExternalFilesDir(null),"fullscreen-back-trace.json"))){output.write(snapshot.getBytes(java.nio.charset.StandardCharsets.UTF_8));}}

        instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
        until("!document.querySelector('.desktop-player-surface')",5000);
        until("Boolean(document.querySelector('[role=dialog]'))",5000);
    }
}
