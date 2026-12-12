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
public class FullscreenLayoutTest {
 private WebView web;
 private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int n=0;n<g.getChildCount();n++){var found=find(g.getChildAt(n));if(found!=null)return found;}}return null;}
 private String js(String source)throws Exception{var latch=new java.util.concurrent.CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue(latch.await(10,java.util.concurrent.TimeUnit.SECONDS));return result[0];}
 private void until(String expression,long timeout)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+timeout;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("Layout condition: "+expression);}
 @Test(timeout=150000) public void fullscreenControlsStayInsideVisibleWindow()throws Exception{
  org.junit.Assume.assumeTrue("Explicit signed-main real torrent layout probe","true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget"))&&"true".equals(InstrumentationRegistry.getArguments().getString("realTorrent")));
  var i=InstrumentationRegistry.getInstrumentation();var c=i.getTargetContext();Activity activity=i.startActivitySync(new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));i.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);until("Boolean(document.querySelector('nav'))",20000);
  js("[...document.querySelectorAll('nav button')].find(b=>['Медиатека','Library'].includes(b.textContent.trim())).click();true");until("[...document.querySelectorAll('button strong')].some(b=>/Sintel/i.test(b.textContent))",20000);
  js("[...document.querySelectorAll('button')].find(b=>b.querySelector('strong')&&/Sintel/i.test(b.textContent)).click();true");until("[...document.querySelectorAll('button')].some(b=>['Воспроизвести','Сначала','Play','Start over'].includes(b.textContent.trim()))",20000);
  js("[...document.querySelectorAll('button')].find(b=>['Воспроизвести','Сначала','Play','Start over'].includes(b.textContent.trim())).click();true");until("Boolean(document.querySelector('.desktop-player-surface')?.__art)&&document.querySelector('video')?.videoWidth>0",90000);
  if("true".equals(InstrumentationRegistry.getArguments().getString("dpadControls"))){
   until("document.activeElement===document.querySelector('.pirate-player')&&!document.querySelector('video').paused",15000);
   i.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);until("document.querySelector('video').paused",5000);
   i.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);until("!document.querySelector('video').paused",5000);
   System.out.println("PASS immediate normal-mode D-pad center without manual focus");
  }
  js("document.querySelector('.desktop-player-surface').__art.fullscreenWeb=true;true");Thread.sleep(1800);js("document.querySelector('.desktop-player-surface').__art.controls.show=true;true");Thread.sleep(400);
  if("true".equals(InstrumentationRegistry.getArguments().getString("dpadControls"))){
   js("document.querySelector('video').currentTime=60;document.querySelector('.pirate-player').focus();true");until("document.querySelector('video').currentTime>=60&&!document.querySelector('video').seeking",30000);
   js("window.qaKeyPosition=document.querySelector('video').currentTime;true");i.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_RIGHT);
   until("document.querySelector('video').currentTime>=qaKeyPosition+9&&document.querySelector('video').currentTime<qaKeyPosition+13&&!document.querySelector('video').seeking",30000);
   js("window.qaKeyPosition=document.querySelector('video').currentTime;true");i.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_LEFT);
   until("document.querySelector('video').currentTime<qaKeyPosition-7&&document.querySelector('video').currentTime>=qaKeyPosition-11&&!document.querySelector('video').seeking",30000);
   i.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);assertEquals("Center pauses the focused player","true",js("document.querySelector('video').paused"));
   i.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);until("!document.querySelector('video').paused",5000);
   System.out.println("PASS fullscreen D-pad forward/back10seconds and center pause/resume");
  }
  var geometry=new org.json.JSONObject(js("(()=>{const rect=e=>{const r=e.getBoundingClientRect();return {left:r.left,right:r.right,top:r.top,bottom:r.bottom,width:r.width,height:r.height}};return {playerClass:document.querySelector('.art-video-player').className,parentClass:document.querySelector('.art-video-player').parentElement.className,rightInset:getComputedStyle(document.documentElement).getPropertyValue('--player-window-inset-right'),bottomPadding:getComputedStyle(document.querySelector('.art-bottom')).padding,ratio:devicePixelRatio,width:innerWidth,height:innerHeight,player:rect(document.querySelector('.art-video-player')),controls:[...document.querySelectorAll('.art-controls-right .art-control')].filter(e=>e.getBoundingClientRect().width>0).map(e=>({name:e.className,...rect(e)}))}})()"));
  var frame=new android.graphics.Rect();int[] origin=new int[2];i.runOnMainSync(()->{web.getWindowVisibleDisplayFrame(frame);web.getLocationOnScreen(origin);});geometry.put("nativeVisible",new org.json.JSONArray(new int[]{frame.left,frame.top,frame.right,frame.bottom}));geometry.put("webOrigin",new org.json.JSONArray(origin));
  try(var out=new java.io.FileOutputStream(new java.io.File(c.getExternalFilesDir(null),"qa-fullscreen-bounds.json"))){out.write(geometry.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}
  var shot=i.getUiAutomation().takeScreenshot();assertNotNull(shot);try(var out=new java.io.FileOutputStream(new java.io.File(c.getExternalFilesDir(null),"qa-fullscreen-bounds.png"))){shot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out);}finally{shot.recycle();}
  System.out.println("FULLSCREEN_GEOMETRY "+geometry);double ratio=geometry.getDouble("ratio");var controls=geometry.getJSONArray("controls");assertTrue(controls.length()>0);
  for(int n=0;n<controls.length();n++){var rect=controls.getJSONObject(n);assertTrue("Control escapes visible window: "+rect,origin[0]+rect.getDouble("left")*ratio>=frame.left-2&&origin[0]+rect.getDouble("right")*ratio<=frame.right+2&&origin[1]+rect.getDouble("bottom")*ratio<=frame.bottom+2);}
  var exit=controls.getJSONObject(controls.length()-1);float x=origin[0]+(float)((exit.getDouble("left")+exit.getDouble("right"))/2*ratio),y=origin[1]+(float)((exit.getDouble("top")+exit.getDouble("bottom"))/2*ratio);
  long now=android.os.SystemClock.uptimeMillis();var down=android.view.MotionEvent.obtain(now,now,android.view.MotionEvent.ACTION_DOWN,x,y,0);var up=android.view.MotionEvent.obtain(now,now+80,android.view.MotionEvent.ACTION_UP,x,y,0);
  try{
   if("true".equals(InstrumentationRegistry.getArguments().getString("dpadExit"))){js("[...document.querySelectorAll('.art-controls-right .art-control')].filter(e=>e.getBoundingClientRect().width>0).at(-1).focus();true");i.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);}
   else{i.sendPointerSync(down);i.sendPointerSync(up);}
  }finally{down.recycle();up.recycle();}
  until("Boolean(document.querySelector('.desktop-player-surface')?.__art)&&!document.querySelector('.desktop-player-surface').__art.fullscreenWeb",5000);
  var mode=c.getSystemService(android.app.UiModeManager.class);
  if(mode.getCurrentModeType()!=android.content.res.Configuration.UI_MODE_TYPE_TELEVISION){
   long portraitEnd=android.os.SystemClock.elapsedRealtime()+8000;while(c.getResources().getConfiguration().orientation!=android.content.res.Configuration.ORIENTATION_PORTRAIT&&android.os.SystemClock.elapsedRealtime()<portraitEnd)Thread.sleep(100);
   assertEquals(android.content.res.Configuration.ORIENTATION_PORTRAIT,c.getResources().getConfiguration().orientation);
  }
  js("document.querySelector('.desktop-player-surface').__art.controls.show=true;true");Thread.sleep(300);
  assertEquals("Normal player must return to its original container","true",js("(()=>{const root=document.querySelector('.art-video-player'),surface=document.querySelector('.desktop-player-surface');const r=root.getBoundingClientRect(),s=surface.getBoundingClientRect();return surface.contains(root)&&Math.abs(r.width-s.width)<2&&Math.abs(r.height-s.height)<2&&r.right<=innerWidth+1})()"));
  System.out.println("PASS fullscreen controls within native visible frame, real exit tap and orientation restored");
 }
}
