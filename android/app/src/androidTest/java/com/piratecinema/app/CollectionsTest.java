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
public class CollectionsTest {
    private WebView web;
    private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
    private String js(String source)throws Exception{var latch=new CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue(latch.await(10,TimeUnit.SECONDS));return result[0];}
    private void until(String expression)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+15000;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("UI condition: "+expression);}
    private static String labels(String value){return value.equals("Избранное")?"['Избранное','Favorites']":"['Смотреть позже','Watch later']";}
    @Test public void collectionsPersistAcrossWebViewReloadAndFilterLibrary()throws Exception{
        org.junit.Assume.assumeTrue("Explicit signed-main collection probe","true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget")));
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertEquals("com.piratecinema.app",context.getPackageName());
        Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);
        until("Boolean(document.querySelector('nav'))");
        String previousBackup=js("localStorage.getItem('pirate-cinema-mobile-pre-restore-backup')");
        String previous=js("localStorage.getItem('pirate-cinema-mobile-collections')");
        try{
            js("[...document.querySelectorAll('nav button')].find(b=>['Медиатека','Library'].includes(b.textContent.trim())).click();true");
            until("[...document.querySelectorAll('button strong')].some(b=>/Sintel/i.test(b.textContent))");
            js("[...document.querySelectorAll('button')].find(b=>b.querySelector('strong')&&/Sintel/i.test(b.textContent)).click();true");
            until("Boolean(document.querySelector('[role=dialog] button[aria-pressed]'))");
            for(String label:new String[]{"Избранное","Смотреть позже"}){
                String button="[...document.querySelectorAll('[role=dialog] button[aria-pressed]')].find(b=>"+labels(label)+".includes(b.textContent.trim()))";
                if(!"true".equals(js(button+".getAttribute('aria-pressed')==='true'"))){js(button+".focus();true");instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);until(button+".getAttribute('aria-pressed')==='true'");}
            }
            instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);until("!document.querySelector('[role=dialog]')");
            instrumentation.runOnMainSync(()->web.reload());Thread.sleep(750);until("Boolean(document.querySelector('nav'))");
            js("[...document.querySelectorAll('nav button')].find(b=>['Медиатека','Library'].includes(b.textContent.trim())).click();true");
            until("[...document.querySelectorAll('button strong')].some(b=>/Sintel/i.test(b.textContent))");
            for(String label:new String[]{"Избранное","Смотреть позже"}){
                js("[...document.querySelectorAll('button[aria-pressed]')].find(b=>"+labels(label)+".includes(b.textContent.trim())).click();true");
                until("[...document.querySelectorAll('button strong')].some(b=>/Sintel/i.test(b.textContent))");
            }
            js("[...document.querySelectorAll('button')].find(b=>b.querySelector('strong')&&/Sintel/i.test(b.textContent)).click();true");
            until("Boolean(document.querySelector('[role=dialog] button[aria-pressed]'))");
            String favorite="[...document.querySelectorAll('[role=dialog] button[aria-pressed]')].find(b=>['Избранное','Favorites'].includes(b.textContent.trim()))";
            assertEquals("Reload lost membership","true",js(favorite+".getAttribute('aria-pressed')==='true'"));
            js(favorite+".focus();true");instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);until(favorite+".getAttribute('aria-pressed')==='false'");
            instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);until("!document.querySelector('[role=dialog]')");
            js("[...document.querySelectorAll('nav button')].find(b=>['Настройки','Settings'].includes(b.textContent.trim())).click();true");
            until("[...document.querySelectorAll('button')].some(b=>['Создать копию','Create backup'].includes(b.textContent.trim()))");
            js("window.qaPromise=Capacitor.nativePromise;window.confirm=()=>true;Capacitor.nativePromise=function(plugin,method,options){if(plugin==='MobileStorage'&&method==='exportBackup'){window.qaExport=options.content;return Promise.resolve({ok:true})}if(plugin==='MobileStorage'&&method==='importBackup')return Promise.resolve({content:window.qaImport});return qaPromise.apply(this,arguments)};[...document.querySelectorAll('details')].forEach(d=>d.open=true);[...document.querySelectorAll('button')].find(b=>['Создать копию','Create backup'].includes(b.textContent.trim())).click();true");
            until("Boolean(window.qaExport)");
            assertEquals("Export lost Watch later","true",js("JSON.parse(qaExport).collections.watchLater.length>0"));
            js("const backup=JSON.parse(qaExport);window.qaMembership=JSON.stringify(backup.collections);backup.collections={favorites:[],watchLater:[]};window.qaImport=JSON.stringify(backup);[...document.querySelectorAll('button')].find(b=>['Восстановить из файла','Restore from file'].includes(b.textContent.trim())).click();true");
            until("JSON.parse(localStorage.getItem('pirate-cinema-mobile-collections')).watchLater.length===0");
            until("document.body.textContent.includes('Резервная копия восстановлена')||document.body.textContent.includes('Backup restored')");
            js("[...document.querySelectorAll('button')].find(b=>['Отменить последнее восстановление','Undo last restore'].includes(b.textContent.trim())).click();true");
            until("JSON.stringify(JSON.parse(localStorage.getItem('pirate-cinema-mobile-collections')))===qaMembership");
        }finally{
            js(previousBackup.equals("null")?"localStorage.removeItem('pirate-cinema-mobile-pre-restore-backup');true":"localStorage.setItem('pirate-cinema-mobile-pre-restore-backup',"+previousBackup+");true");
            js(previous.equals("null")?"localStorage.removeItem('pirate-cinema-mobile-collections');true":"localStorage.setItem('pirate-cinema-mobile-collections',"+previous+");true");
            instrumentation.runOnMainSync(()->web.reload());
        }
    }
}
