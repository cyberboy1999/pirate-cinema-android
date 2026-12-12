package com.piratecinema.app;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.runner.RunWith;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class PhoneUiTest {
    private WebView web;
    private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
    private String js(String source)throws Exception{var latch=new CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue(latch.await(10,TimeUnit.SECONDS));return result[0];}
    private void until(String expression)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+15000;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("UI condition: "+expression);}
    private Activity activity;
    @Before public void launchPhone()throws Exception{
        org.junit.Assume.assumeTrue("Explicit phone QA only","true".equals(InstrumentationRegistry.getArguments().getString("phoneUi"))&&(android.os.Build.MODEL.contains("sdk_gphone")||("true".equals(InstrumentationRegistry.getArguments().getString("physicalPhone"))&&"true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget")))));
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();
        activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);
        until("Boolean(document.querySelector('nav'))");
        until("(()=>{const b=[...document.querySelectorAll('button')].find(b=>['Начать','Get started'].includes(b.textContent.trim()));return !b||!b.disabled})()");
        js("[...document.querySelectorAll('button')].find(b=>['Начать','Get started'].includes(b.textContent.trim()))?.click();[...document.querySelectorAll('nav button')].find(b=>['Настройки','Settings'].includes(b.textContent.trim())).click();true");
        until("[...document.querySelectorAll('button')].some(b=>b.textContent.trim()==='English')");
        js("[...document.querySelectorAll('button')].find(b=>b.textContent.trim()==='English').click();true");
        until("document.querySelector('nav [aria-current=page]').textContent.trim()==='Settings'");
    }
    @After public void cleanup()throws Exception{if(web!=null){js("if(window.qaNative)Capacitor.nativePromise=qaNative;if(window.qaFetch)window.fetch=qaFetch;if(window.qaConfirmOriginal)window.confirm=qaConfirmOriginal;true");InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.reload());}}
    private void nav(String label)throws Exception{js("[...document.querySelectorAll('nav button')].find(b=>b.textContent.trim()==='"+label+"').click();true");until("document.querySelector('nav [aria-current=page]').textContent.trim()==='"+label+"'");}
    private boolean ime(){boolean[] shown={false};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{var insets=web.getRootWindowInsets();shown[0]=insets!=null&&insets.isVisible(android.view.WindowInsets.Type.ime());});return shown[0];}
    private void tapInput(String selector)throws Exception{
        var point=new org.json.JSONObject(js("(()=>{const r=document.querySelector('"+selector+"').getBoundingClientRect();return {x:r.x+r.width/2,y:r.y+r.height/2,ratio:devicePixelRatio}})()"));int[] location=new int[2];InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.getLocationOnScreen(location));
        float x=location[0]+(float)(point.getDouble("x")*point.getDouble("ratio")),y=location[1]+(float)(point.getDouble("y")*point.getDouble("ratio"));long now=android.os.SystemClock.uptimeMillis();var down=android.view.MotionEvent.obtain(now,now,0,x,y,0);var up=android.view.MotionEvent.obtain(now,now+50,1,x,y,0);InstrumentationRegistry.getInstrumentation().sendPointerSync(down);InstrumentationRegistry.getInstrumentation().sendPointerSync(up);down.recycle();up.recycle();
    }
    @Test public void searchImeAndTabState()throws Exception{
        nav("Search");
        js("window.qaSearchCalls=0;window.qaNative=Capacitor.nativePromise;Capacitor.nativePromise=function(plugin,method,options){if(plugin==='TorrentSearch'&&method==='search'){qaSearchCalls++;if(window.qaBlockRefresh)return new Promise(()=>{});return Promise.resolve({source:'qa',updatedAt:Date.now(),results:[{hash:'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa',title:'Phone fixture long title for wrapping and result actions',magnet:'magnet:?xt=urn:btih:aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa',size:'1 MB',seeders:1,peers:1,quality:'1080p',year:2026}]});}return qaNative.apply(this,arguments)};true");
        tapInput("input");long end=android.os.SystemClock.elapsedRealtime()+8000;while(!ime()&&android.os.SystemClock.elapsedRealtime()<end)Thread.sleep(100);assertTrue("IME must open on phone tap",ime());
        js("var input=document.querySelector('input');Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(input,'Phone query');input.dispatchEvent(new Event('input',{bubbles:true}));true");
        until("document.querySelector('input').value==='Phone query'");
        js("document.querySelector('form').requestSubmit();true");until("document.body.textContent.includes('Phone fixture')");
        end=android.os.SystemClock.elapsedRealtime()+8000;while(ime()&&android.os.SystemClock.elapsedRealtime()<end)Thread.sleep(100);assertFalse("Submitted search must dismiss IME; DOM focus="+js("document.activeElement?.tagName"),ime());
        assertEquals("Result actions overflow","true",js("[...document.querySelectorAll('article button')].every(b=>b.scrollWidth<=b.clientWidth+1)"));
        nav("Library");assertEquals("Library inherited search query","\"\"",js("document.querySelector('input').value"));
        js("var input=document.querySelector('input');Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(input,'Library only');input.dispatchEvent(new Event('input',{bubbles:true}));true");until("document.querySelector('input').value==='Library only'");
        // Exercise return after the controller's real 60-second cache expires.
        Thread.sleep(31000);Thread.sleep(31000);js("window.qaBlockRefresh=true;true");
        nav("Search");Thread.sleep(1200);assertEquals("Returning to Search repeated native lookup","1",js("window.qaSearchCalls"));assertEquals("Search query lost on tab change","\"Phone query\"",js("document.querySelector('input').value"));assertEquals("Results lost on tab change","true",js("document.body.textContent.includes('Phone fixture')"));
    }
    @Test public void allTabsDialogsAndNoNewerUpdate()throws Exception{
        InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{var value=new android.util.TypedValue();assertTrue(activity.getTheme().resolveAttribute(android.R.attr.windowBackground,value,true));assertEquals("System-bar inset background must stay dark",android.graphics.Color.rgb(8,8,8),value.data);});
        for(String label:new String[]{"Home","Search","Library","RuTube","Settings"}){nav(label);assertEquals("Page exceeds phone viewport: "+label,"true",js("document.documentElement.scrollWidth<=innerWidth+1"));}
        js("window.qaFetch=window.fetch;window.fetch=function(url,options){if(String(url).includes('api.github.com/repos/cyberboy1999/pirate-cinema-android/releases'))return Promise.resolve(new Response(JSON.stringify([{tag_name:'v0.6.2',assets:[{name:'Pirate-Cinema-Android-0.6.2-arm32-arm64.apk',browser_download_url:'https://github.com/cyberboy1999/pirate-cinema-android/releases/download/v0.6.2/Pirate-Cinema-Android-0.6.2-arm32-arm64.apk'}]}]),{status:200,headers:{'Content-Type':'application/json'}}));return qaFetch.apply(this,arguments)};[...document.querySelectorAll('details')].forEach(d=>d.open=true);[...document.querySelectorAll('button')].find(b=>b.textContent.trim()==='Check for updates').click();true");
        until("document.body.textContent.includes('No newer Android APK release was found')");
        js("window.qaConfirmOriginal=window.confirm;window.confirm=message=>{window.qaConfirmMessage=message;return false};window.qaNative=Capacitor.nativePromise;Capacitor.nativePromise=function(plugin,method,options){if(plugin==='MobileStorage'&&method==='importBackup')return Promise.resolve({content:JSON.stringify({schema:3,serverUrl:'http://127.0.0.1:3030',player:'system',history:{},metadata:{},collections:{favorites:[],watchLater:[]}})});return qaNative.apply(this,arguments)};[...document.querySelectorAll('button')].find(b=>b.textContent.trim()==='Restore from file').click();true");
        until("window.qaConfirmMessage?.startsWith('Restore history, metadata, collections')");
        nav("Library");js("document.querySelector('button[aria-label=\"Add magnet link\"]').click();true");until("Boolean(document.querySelector('textarea'))");
        assertEquals("Import dialog not localized","true",js("document.body.textContent.includes('Add torrent')&&document.body.textContent.includes('Open .torrent')"));
        assertEquals("Import dialog exceeds viewport","true",js("(()=>{const r=document.querySelector('textarea').getBoundingClientRect();return r.left>=0&&r.right<=innerWidth})()"));
        tapInput("textarea");long imeDeadline=android.os.SystemClock.elapsedRealtime()+8000;while(!ime()&&android.os.SystemClock.elapsedRealtime()<imeDeadline)Thread.sleep(100);assertTrue("Import textarea must open IME",ime());
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);imeDeadline=android.os.SystemClock.elapsedRealtime()+8000;while(ime()&&android.os.SystemClock.elapsedRealtime()<imeDeadline)Thread.sleep(100);assertFalse("Back must hide IME",ime());assertEquals("First Back closed import instead of IME","true",js("Boolean(document.querySelector('textarea'))"));
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);until("!document.querySelector('textarea')");
        nav("RuTube");assertEquals("Torrent FAB on RuTube","false",js("Boolean(document.querySelector('button[aria-label=\"Add magnet link\"]'))"));
    }
}
