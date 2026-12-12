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
    private void until(String expression)throws Exception{until(expression,30000);}
    private void until(String expression,long timeout)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+timeout;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("HLS condition: "+expression+"; diagnostics="+js("JSON.stringify({events:window.qaHlsEvents||[],level:window.qaHls?.media?window.qaHls.currentLevel:null,next:window.qaHls?.media?window.qaHls.nextLoadLevel:null,audio:window.qaHls?.media?window.qaHls.audioTrack:null,error:window.qaHlsError,hasHls:!!window.qaHls,body:document.body.innerText.slice(-2500),supported:window.Hls?.isSupported(),video:document.querySelector('video')?.readyState,paused:document.querySelector('video')?.paused,seeking:document.querySelector('video')?.seeking,time:document.querySelector('video')?.currentTime,subtitle:window.qaHls?.subtitleTrack,captions:window.qaHls?.subtitleDisplay,options:window.qaLastOptions&&{autoplay:qaLastOptions.autoplay,loop:qaLastOptions.loop},src:document.querySelector('video')?.currentSrc,alerts:[...document.querySelectorAll('[role=alert]')].map(e=>e.textContent)})"));}
    private void select(String label)throws Exception{
        String target="[...document.querySelectorAll('.art-setting-item')].find(e=>e.getBoundingClientRect().height>0&&!e.classList.contains('art-setting-item-back')&&e.querySelector('.art-setting-item-left')?.textContent.trim()===("+org.json.JSONObject.quote(label)+"))";
        until("Boolean("+target+")");
        assertEquals("Setting must exist before clicking: "+label,"true",js("(()=>{const item="+target+";if(!item)return false;item.click();return true})()"));
    }
    @Test public void actualHlsQualityAudioSubtitleControls()throws Exception{
        org.junit.Assume.assumeTrue("Explicit fixture/network test only","true".equals(InstrumentationRegistry.getArguments().getString("ownedHls")));
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertTrue(context.getPackageName().endsWith(".dev")||("true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget"))&&context.getPackageName().equals("com.piratecinema.app")));
        File directory=new File(context.getCacheDir(),"qa-hls-fixture");assertTrue(directory.isDirectory()||directory.mkdirs());
        var assets=instrumentation.getContext().getAssets();String[] fixtureNames=assets.list("hls-fixture");assertTrue("Run scripts/new-hls-fixture.ps1 before assembling instrumentation",fixtureNames!=null&&fixtureNames.length>0);
        for(String name:fixtureNames){
            assertTrue("Only owned flat media files are accepted",name.matches("[A-Za-z0-9._-]+\\.(m3u8|ts|vtt)"));
            try(var source=assets.open("hls-fixture/"+name);var output=new FileOutputStream(new File(directory,name))){byte[] buffer=new byte[8192];int count;while((count=source.read(buffer))!=-1)output.write(buffer,0,count);}
        }
        assertTrue("Owned master playlist missing",new File(directory,"master.m3u8").isFile());
        var blocked=new java.util.concurrent.atomic.AtomicBoolean(false);
        var blockedRequests=new java.util.concurrent.atomic.AtomicInteger();
        Throwable primaryFailure=null;
        ServerSocket server=new ServerSocket(19090,8,InetAddress.getByName("127.0.0.1"));server.setSoTimeout(200);
        ExecutorService workers=Executors.newFixedThreadPool(4);
        Thread listener=new Thread(()->{while(!server.isClosed())try{var socket=server.accept();workers.submit(()->{try(var client=socket){
            client.setSoTimeout(5000);var input=new BufferedReader(new InputStreamReader(client.getInputStream(),java.nio.charset.StandardCharsets.US_ASCII));String request=input.readLine();if(request==null)return;
            for(String line;(line=input.readLine())!=null&&!line.isEmpty();){}
            if(blocked.get()){blockedRequests.incrementAndGet();client.getOutputStream().write("HTTP/1.1 503 Service Unavailable\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".getBytes(java.nio.charset.StandardCharsets.US_ASCII));return;}
            System.out.println("OWNED HLS HTTP "+request);String name=URI.create(request.split(" ")[1]).getPath().substring(1);File file=new File(directory,name).getCanonicalFile();
            if(!file.getPath().startsWith(directory.getCanonicalPath()+File.separator)||!file.isFile()||file.length()>4*1024*1024)return;
            String type=name.endsWith("m3u8")?"application/vnd.apple.mpegurl":name.endsWith("vtt")?"text/vtt":"video/mp2t";
            var output=client.getOutputStream();output.write(("HTTP/1.1 200 OK\r\nContent-Type: "+type+"\r\nAccess-Control-Allow-Origin: *\r\nContent-Length: "+file.length()+"\r\nConnection: close\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            try(var source=new FileInputStream(file)){byte[] buffer=new byte[8192];int count;while((count=source.read(buffer))!=-1)output.write(buffer,0,count);}
        }catch(Exception ignored){}});}catch(SocketTimeoutException ignored){}catch(Exception error){if(server.isClosed())return;}},"owned-hls-http");listener.setDaemon(true);listener.start();
        try{
            Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);until("Boolean(document.querySelector('nav'))");
            js("[...document.querySelectorAll('nav button')].find(b=>['Настройки','Settings'].includes(b.textContent.trim()))?.click();true");until("[...document.querySelectorAll('button')].some(b=>b.textContent.trim()==='Русский')");js("[...document.querySelectorAll('button')].find(b=>b.textContent.trim()==='Русский').click();true");until("[...document.querySelectorAll('nav button')].some(b=>b.textContent.trim()==='Медиатека')");
            // Replace only the test media URL, preserving production HLS decoding and menu code.
            js("window.qaHlsHistory=localStorage.getItem('pirate-cinema-mobile-history');window.qaHlsNativeOriginal=Capacitor.nativePromise;Capacitor.nativePromise=function(plugin,method,options){if(plugin==='ExternalPlayer'&&method==='prepare')return qaHlsNativeOriginal.call(this,plugin,method,{...options,url:'http://127.0.0.1:19090/master.m3u8'});return qaHlsNativeOriginal.apply(this,arguments)};window.qaArtClass=window.Artplayer;window.qaHlsClass=window.Hls;Object.defineProperty(window,'Artplayer',{configurable:true,set(value){window.qaArtClass=value},get(){return window.qaArtClass&&new Proxy(window.qaArtClass,{construct(target,args){window.qaLastOptions=args[0];return Reflect.construct(target,[{...args[0],url:'http://127.0.0.1:19090/master.m3u8',type:'m3u8',muted:true}],target)}})}});Object.defineProperty(window,'Hls',{configurable:true,set(value){window.qaHlsClass=value},get(){return window.qaHlsClass&&new Proxy(window.qaHlsClass,{construct(target,args){window.qaHls=Reflect.construct(target,args,target);window.qaHlsEvents=[];window.qaHls.on(target.Events.ERROR,(_,data)=>{window.qaHlsError={details:data.details,fatal:data.fatal,reason:data.reason};qaHlsEvents.push({kind:'error',details:data.details,fatal:data.fatal,reason:data.reason,buffer:data.bufferInfo});if(qaHlsEvents.length>40)qaHlsEvents.shift()});for(const kind of [target.Events.LEVEL_SWITCHING,target.Events.LEVEL_SWITCHED,target.Events.FRAG_LOADING,target.Events.FRAG_BUFFERED])window.qaHls.on(kind,(_,data)=>{qaHlsEvents.push({kind,level:data.level??data.frag?.level,sn:data.frag?.sn,start:data.frag?.start,end:data.frag?.end});if(qaHlsEvents.length>40)qaHlsEvents.shift()});return window.qaHls}})}});[...document.querySelectorAll('nav button')].find(b=>b.textContent.trim()==='Медиатека').click();true");
            until("[...document.querySelectorAll('button strong')].some(b=>b.textContent.includes('Sintel'))");
            js("[...document.querySelectorAll('button')].find(b=>b.querySelector('strong')&&b.textContent.includes('Sintel')).click();true");
            until("Boolean([...document.querySelectorAll('button')].find(b=>['Воспроизвести','Сначала'].includes(b.textContent.trim())))");
            js("[...document.querySelectorAll('button')].find(b=>['Воспроизвести','Сначала'].includes(b.textContent.trim())).click();true");
            until("Boolean(window.qaHls&&document.querySelector('video')?.videoWidth>0&&document.querySelector('video').currentTime>1)");
            assertEquals("2",js("window.qaHls.levels.length"));assertEquals("2",js("window.qaHls.audioTracks.length"));assertEquals("1",js("window.qaHls.subtitleTracks.length"));
            js("window.qaPreviousHls=window.qaHls;document.querySelector('video').loop=true;document.querySelector('.desktop-player-surface').__art.setting.show=true;true");select("Качество");select("480p");
            until("window.qaHls!==window.qaPreviousHls&&Boolean(window.qaHls?.media)");
            until("window.qaHls.currentLevel>=0&&window.qaHls.levels[window.qaHls.currentLevel].height===480");
            js("document.querySelector('.desktop-player-surface').__art.setting.show=false;document.querySelector('.desktop-player-surface').__art.setting.show=true;true");select("Звуковая дорожка");select("Russian owned");until("window.qaHls.audioTrack===1");
            js("document.querySelector('.desktop-player-surface').__art.setting.show=false;document.querySelector('.desktop-player-surface').__art.setting.show=true;true");select("Субтитры");select("English captions");until("window.qaHls.subtitleTrack===0&&window.qaHls.subtitleDisplay");

            int qualityCycles=Integer.parseInt(InstrumentationRegistry.getArguments().getString("qualityCycles","0"));
            for(int cycle=0;cycle<qualityCycles;cycle++){
                String quality=cycle%2==0?"240p":"480p";
                int height=cycle%2==0?240:480;
                js("document.querySelector('.desktop-player-surface').__art.setting.show=false;document.querySelector('.desktop-player-surface').__art.setting.show=true;true");
                js("window.qaPreviousHls=window.qaHls;true");
                select("Качество");select(quality);
                until("window.qaHls!==window.qaPreviousHls&&Boolean(window.qaHls?.media)");
                until("window.qaHls.currentLevel>=0&&window.qaHls.levels[window.qaHls.currentLevel].height==="+height,45000);
                until("document.querySelector('video').readyState>=3&&!document.querySelector('video').seeking&&!document.querySelector('video').paused",30000);
                js("document.querySelector('.desktop-player-surface').__art.setting.show=false;window.qaCycleTime=document.querySelector('video').currentTime;true");
                until("(()=>{const v=document.querySelector('video');return v.videoWidth>0&&!v.paused&&!v.error&&(v.currentTime>qaCycleTime+1||v.currentTime<qaCycleTime-1)})()",15000);
                assertEquals("Quality cycle must not require recovery","false",js("Boolean(document.querySelector('.desktop-player [role=alert]'))"));
                until("window.qaHls.audioTrack===1&&window.qaHls.subtitleTrack===0&&window.qaHls.subtitleDisplay",15000);
                System.out.println("PASS quality cycle="+cycle+" height="+height);
            }

            if("true".equals(InstrumentationRegistry.getArguments().getString("lifecycleProbe"))){
                js("document.querySelector('.desktop-player-surface').__art.setting.show=false;document.querySelector('video').pause();window.qaBackgroundTime=document.querySelector('video').currentTime;true");
                instrumentation.runOnMainSync(()->activity.moveTaskToBack(true));
                until("document.hidden&&document.querySelector('video').paused");
                instrumentation.runOnMainSync(()->context.startActivity(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP)));
                until("!document.hidden&&Boolean(document.querySelector('video'))");
                assertEquals("Background must preserve paused position","true",js("document.querySelector('video').paused&&Math.abs(document.querySelector('video').currentTime-qaBackgroundTime)<1"));
                if("true".equals(InstrumentationRegistry.getArguments().getString("lockProbe"))){
                    var keyguard=context.getSystemService(android.app.KeyguardManager.class);
                    assertFalse("Do not automate a protected lock screen",keyguard.isDeviceSecure());
                    instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_SLEEP);
                    try {
                    long powerEnd=android.os.SystemClock.elapsedRealtime()+5000;
                    var power=context.getSystemService(android.os.PowerManager.class);
                    while(power.isInteractive()&&android.os.SystemClock.elapsedRealtime()<powerEnd)Thread.sleep(100);
                    assertFalse("Display must really sleep",power.isInteractive());
                    until("document.hidden&&document.querySelector('video').paused");
                    Thread.sleep(2000);
                    } finally {
                    instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_WAKEUP);
                    try(var command=new android.os.ParcelFileDescriptor.AutoCloseInputStream(instrumentation.getUiAutomation().executeShellCommand("wm dismiss-keyguard"))){command.readAllBytes();}
                    }
                    long unlockedEnd=android.os.SystemClock.elapsedRealtime()+8000;
                    while(keyguard.isKeyguardLocked()&&android.os.SystemClock.elapsedRealtime()<unlockedEnd)Thread.sleep(100);
                    assertFalse("Keyguard must actually dismiss before app input",keyguard.isKeyguardLocked());
                    until("!document.hidden&&document.hasFocus()&&document.querySelector('video').paused");
                    assertEquals("Lock must preserve paused position","true",js("Math.abs(document.querySelector('video').currentTime-qaBackgroundTime)<1"));
                    System.out.println("PASS physical screen sleep/wake and unlocked-keyguard restoration");
                }
                js("document.querySelector('.desktop-player-surface').__art.fullscreenWeb=true;true");
                long rotationEnd=android.os.SystemClock.elapsedRealtime()+10000;
                while(context.getResources().getConfiguration().orientation!=android.content.res.Configuration.ORIENTATION_LANDSCAPE&&android.os.SystemClock.elapsedRealtime()<rotationEnd)Thread.sleep(100);
                assertEquals(android.content.res.Configuration.ORIENTATION_LANDSCAPE,context.getResources().getConfiguration().orientation);
                System.out.println("HLS before Back focus="+js("document.hasFocus()")+" requested="+activity.getRequestedOrientation());
                instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
                until("Boolean(document.querySelector('.desktop-player-surface')?.__art)&&!document.querySelector('.desktop-player-surface').__art.fullscreenWeb");
                rotationEnd=android.os.SystemClock.elapsedRealtime()+10000;
                while(context.getResources().getConfiguration().orientation!=android.content.res.Configuration.ORIENTATION_PORTRAIT&&android.os.SystemClock.elapsedRealtime()<rotationEnd)Thread.sleep(100);
                assertEquals(android.content.res.Configuration.ORIENTATION_PORTRAIT,context.getResources().getConfiguration().orientation);
                until("Boolean(document.querySelector('.desktop-player-surface')?.__art)&&!document.querySelector('.desktop-player-surface').__art.fullscreenWeb");
                js("document.querySelector('video').play();true");
                until("!document.querySelector('video').paused&&document.querySelector('video').currentTime>qaBackgroundTime+.5");
                System.out.println("PASS HLS real background, pause/position preservation and landscape/portrait Back");
            }

            if("true".equals(InstrumentationRegistry.getArguments().getString("rebufferProbe"))){
                blockedRequests.set(0);blocked.set(true);
                try{
                    js("window.qaRebufferAt=document.querySelector('video').currentTime;qaHls.stopLoad();qaHls.trigger(Hls.Events.BUFFER_FLUSHING,{startOffset:0,endOffset:Infinity});qaHls.startLoad(qaRebufferAt);true");
                    until("document.querySelector('video').readyState<3",15000);
                    long blockedEnd=android.os.SystemClock.elapsedRealtime()+30000;
                    while(blockedRequests.get()==0&&android.os.SystemClock.elapsedRealtime()<blockedEnd)Thread.sleep(100);
                    assertTrue("Actual HLS segment requests must fail while unbuffered",blockedRequests.get()>0);
                }finally{blocked.set(false);}
                js("const retry=document.querySelector('.desktop-player [role=alert] button');if(retry)retry.click();else{qaHls.startLoad(document.querySelector('video').currentTime);document.querySelector('video').play()}true");
                until("(()=>{const v=document.querySelector('video');return v.videoWidth>0&&!v.paused&&!v.error&&(v.currentTime>qaRebufferAt+1||v.currentTime<qaRebufferAt-1)})()",60000);
                System.out.println("PASS unbuffered HLS HTTP503 segment failure/recovery, blockedRequests="+blockedRequests.get());
            }

            if("true".equals(InstrumentationRegistry.getArguments().getString("retryProbe"))){
                js("document.querySelector('.desktop-player-surface').__art.setting.show=false;document.querySelector('video').currentTime=4;true");
                until("document.querySelector('video').currentTime>=4&&!document.querySelector('video').seeking");
                js("document.querySelector('video').pause();window.qaResume=document.querySelector('video').currentTime;window.qaOldHls=qaHls;window.qaOldArt=document.querySelector('.desktop-player-surface').__art;qaOldArt.fullscreenWeb=true;qaHls.trigger(Hls.Events.ERROR,{type:Hls.ErrorTypes.NETWORK_ERROR,details:Hls.ErrorDetails.FRAG_LOAD_ERROR,fatal:true});true");
                until("document.querySelector('.desktop-player [role=alert]')?.textContent.includes('Проверьте подключение')");
                assertEquals("Error recovery must be visible outside fullscreen","false",js("document.querySelector('.desktop-player-surface').__art.fullscreenWeb"));
                blocked.set(true);
                js("document.querySelector('.desktop-player [role=alert] button').click();true");
                until("window.qaHls!==window.qaOldHls&&Boolean(document.querySelector('video'))");
                assertEquals("Old ArtPlayer must be destroyed","true",js("qaOldArt.isDestroy"));
                assertEquals("Old HLS must release its media","true",js("qaOldHls.media===null"));
                assertEquals("Blocked source must not have decoded metadata","0",js("document.querySelector('video').readyState"));
                js("qaHls.trigger(Hls.Events.ERROR,{type:Hls.ErrorTypes.NETWORK_ERROR,details:Hls.ErrorDetails.MANIFEST_LOAD_ERROR,fatal:true});true");
                until("Boolean(document.querySelector('.desktop-player [role=alert] button'))");
                blocked.set(false);
                js("document.querySelector('.desktop-player [role=alert] button').click();true");
                until("document.querySelector('video')?.videoWidth>0&&!document.querySelector('video').paused&&document.querySelector('video').currentTime>=qaResume-.5&&document.querySelector('video').currentTime<qaResume+4");
                assertEquals("Only one player instance may remain","1",js("Artplayer.instances.length"));
                js("window.qaPrepareOriginal=Capacitor.nativePromise;window.qaCancelNext=true;Capacitor.nativePromise=function(plugin,method,options){if(plugin==='ExternalPlayer'&&method==='prepare'&&qaCancelNext){qaCancelNext=false;return Promise.resolve({ok:false,cancelled:true})}return qaPrepareOriginal.apply(this,arguments)};qaHls.trigger(Hls.Events.ERROR,{type:Hls.ErrorTypes.NETWORK_ERROR,details:Hls.ErrorDetails.FRAG_LOAD_ERROR,fatal:true});true");
                until("Boolean(document.querySelector('.desktop-player [role=alert] button'))");
                js("document.querySelector('.desktop-player [role=alert] button').click();true");
                until("document.querySelector('.system-player [role=alert]')?.textContent.includes('Подготовка потока отменена')");
                assertEquals("Cancelled preparation must not spin forever","false",js("Boolean(document.querySelector('.system-player [role=status]'))"));
                js("document.querySelector('.player-choices button').click();true");
                until("document.querySelector('video')?.videoWidth>0&&!document.querySelector('video').paused&&document.querySelector('video').currentTime>=qaResume-.5");
                assertEquals("Retry must clear the error","false",js("Boolean(document.querySelector('.system-player [role=alert]'))"));
                js("document.querySelector('video').playbackRate=0;true");
                assertEquals("Stall probe must retain play intent","false",js("document.querySelector('video').paused"));
                until("document.querySelector('.desktop-player [role=alert]')?.textContent.includes('Воспроизведение остановилось')",45000);
                var screenshot=instrumentation.getUiAutomation().takeScreenshot();assertNotNull("Stall UI screenshot",screenshot);
                try(var output=new FileOutputStream(new File(context.getExternalFilesDir(null),"hls-stall-ui.png"))){assertTrue(screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,output));}finally{screenshot.recycle();}
                js("document.querySelector('.desktop-player [role=alert] button').focus();true");
                instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);
                until("document.querySelector('video')?.videoWidth>0&&!document.querySelector('video').paused&&document.querySelector('video').playbackRate>0&&document.querySelector('video').currentTime>=qaResume-.5");

            }
            System.out.println("PASS owned HLS: decoded video, 2 qualities, 2 audio tracks, subtitle selection through gear");
        }catch(Exception|AssertionError failure){primaryFailure=failure;throw failure;}finally{
            try{if(web!=null){for(int i=0;i<3&&"true".equals(js("Boolean(document.querySelector('.desktop-player-surface'))"));i++){instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);Thread.sleep(350);}js("[...document.querySelectorAll('nav button')].find(b=>['Главная','Home'].includes(b.textContent.trim()))?.click();true");until("!document.querySelector('.desktop-player-surface')");js("if(window.qaHlsNativeOriginal)Capacitor.nativePromise=qaHlsNativeOriginal;if(window.qaHlsHistory===null)localStorage.removeItem('pirate-cinema-mobile-history');else if(typeof window.qaHlsHistory==='string')localStorage.setItem('pirate-cinema-mobile-history',qaHlsHistory);true");instrumentation.runOnMainSync(()->web.reload());}}
            catch(Exception|AssertionError cleanup){if(primaryFailure!=null)primaryFailure.addSuppressed(cleanup);else throw cleanup;}
            finally{server.close();workers.shutdownNow();listener.join(1000);File[] owned=directory.listFiles();if(owned!=null)for(File file:owned)if(file.isFile()&&file.getName().matches("[A-Za-z0-9._-]+\\.(m3u8|ts|vtt)"))file.delete();directory.delete();}
        }
    }
}
