package com.piratecinema.app;
import android.app.Activity;
import android.content.Intent;
import android.view.*;
import android.webkit.WebView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class NativeBridgeResultTest {
 private WebView web;
 private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
 private static View gear(View v){if("Настройки просмотра".contentEquals(v.getContentDescription()==null?"":v.getContentDescription()))return v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=gear(g.getChildAt(i));if(found!=null)return found;}}return null;}
 private String js(String source)throws Exception{var latch=new java.util.concurrent.CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue(latch.await(10,java.util.concurrent.TimeUnit.SECONDS));return result[0];}
 private void until(String expression,long timeout)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+timeout;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("Bridge result timeout: "+js("JSON.stringify({result:window.qaBridgeResult,error:window.qaBridgeError})"));}
 private NativePlayerActivity nativeActivity()throws Exception{NativePlayerActivity[] current={null};long end=android.os.SystemClock.elapsedRealtime()+90000;while(current[0]==null&&android.os.SystemClock.elapsedRealtime()<end){InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{for(Activity a:androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED))if(a instanceof NativePlayerActivity)current[0]=(NativePlayerActivity)a;});Thread.sleep(100);}assertNotNull("Native player did not open",current[0]);return current[0];}
 @Test(timeout=150000) public void episodeReturnsThroughProductionCapacitorBridgeAfterRecreation()throws Exception{
  org.junit.Assume.assumeTrue("Explicit signed-main real torrent probe","true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget"))&&"true".equals(InstrumentationRegistry.getArguments().getString("realTorrent")));
  var i=InstrumentationRegistry.getInstrumentation();var c=i.getTargetContext();Activity main=i.startActivitySync(new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));i.runOnMainSync(()->web=find(main.getWindow().getDecorView()));assertNotNull(web);until("Boolean(window.Capacitor&&document.querySelector('nav'))",20000);
  js("window.qaBridgeResult=null;window.qaBridgeError=null;Capacitor.nativePromise('ExternalPlayer','open',{url:'http://127.0.0.1:3030/torrents/08ada5a7a6183aae1e09d831df6748d566095a10/stream/5',title:'Sintel bridge QA',preferred:'internal',positionMs:15000,episodeId:7,episodes:[{id:7,name:'Episode one'},{id:42,name:'Episode two'}],language:'ru'}).then(v=>window.qaBridgeResult=v).catch(e=>window.qaBridgeError=String(e));true");
  var original=nativeActivity();i.runOnMainSync(original::recreate);Thread.sleep(1000);var restored=nativeActivity();assertNotSame(original,restored);
  i.runOnMainSync(()->{var button=gear(restored.getWindow().getDecorView());assertNotNull(button);button.performClick();});
  NativePlayerTest.clickDialogText("Файл / серия");NativePlayerTest.clickDialogText("Episode two");
  until("window.qaBridgeResult?.nextEpisodeId===42",15000);assertEquals("true",js("qaBridgeResult.ok&&!qaBridgeResult.completed"));System.out.println("PASS production Capacitor episode result after native recreation");
 }
 @Test(timeout=60000) public void nativeErrorReturnsExternalFallbackThroughProductionBridge()throws Exception{
  org.junit.Assume.assumeTrue("Explicit signed-main bridge probe","true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget")));
  var i=InstrumentationRegistry.getInstrumentation();var c=i.getTargetContext();Activity main=i.startActivitySync(new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));i.runOnMainSync(()->web=find(main.getWindow().getDecorView()));assertNotNull(web);until("Boolean(window.Capacitor&&document.querySelector('nav'))",20000);
  js("window.qaBridgeResult=null;window.qaBridgeError=null;Capacitor.nativePromise('ExternalPlayer','open',{url:'http://127.0.0.1:3030/qa-owned-missing.mp4',title:'Owned missing fixture',preferred:'internal',positionMs:15000,language:'ru'}).then(v=>window.qaBridgeResult=v).catch(e=>window.qaBridgeError=String(e));true");
  nativeActivity();NativePlayerTest.clickDialogText("Другой плеер");until("Boolean(window.qaBridgeResult)",15000);
  assertEquals("true",js("qaBridgeResult.ok&&qaBridgeResult.requestExternal&&!qaBridgeResult.completed&&qaBridgeResult.positionMs===15000"));
 }

}
