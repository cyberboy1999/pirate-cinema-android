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
public class SettingsNavigationTest {
    private WebView web;
    private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
    private String js(String source)throws Exception{var latch=new CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue(latch.await(10,TimeUnit.SECONDS));return result[0];}
    private void until(String expression)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+15000;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("UI condition: "+expression);}
    private void navigate(String section)throws Exception{js("[...document.querySelectorAll('nav button')].find(b=>b.textContent.trim()==='"+section+"').click();true");until("document.querySelector('nav [aria-current=page]').textContent.trim()==='"+section+"'");}
    @Test public void compactSettingsAndAllTabsRemainNavigable()throws Exception{
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertTrue(context.getPackageName().endsWith(".dev"));
        Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);until("Boolean(document.querySelector('nav'))");
        js("[...document.querySelectorAll('button')].find(b=>['Начать','Get started'].includes(b.textContent.trim()))?.click();true");
        until("![...document.querySelectorAll('button')].some(b=>['Начать','Get started'].includes(b.textContent.trim()))");
        instrumentation.runOnMainSync(()->assertFalse("Dark application requires light status icons",new androidx.core.view.WindowInsetsControllerCompat(activity.getWindow(),activity.getWindow().getDecorView()).isAppearanceLightStatusBars()));
        for(String section:new String[]{"Настройки","Главная","Поиск","Медиатека","RuTube","Настройки"}){
            navigate(section);
            assertEquals("Fields must not start editing in "+section,"true",js("!document.activeElement?.matches('input:not([readonly]),textarea:not([readonly])')"));
            assertEquals("No horizontal overflow in "+section,"true",js("document.documentElement.scrollWidth<=innerWidth+1"));
        }
        until("Boolean(document.querySelector('#settings-title'))");
        assertEquals("true",js("document.querySelectorAll('details').length>=2&&[...document.querySelectorAll('details')].every(d=>!d.open)"));
        js("document.querySelector('summary').focus();true");instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);
        until("document.querySelector('details').open");
        // Opt-out must remove the public catalog as well as future metadata lookups.
        String old=js("document.querySelector('#settings-metadata').parentElement.querySelector('[role=switch]').getAttribute('aria-checked')");
        if("\"true\"".equals(old))js("document.querySelector('#settings-metadata').parentElement.querySelector('[role=switch]').click();true");
        navigate("Главная");assertEquals("true",js("!document.querySelector('[aria-label=\"Каталог фильмов и сериалов\"]')"));
        navigate("Настройки");if("\"true\"".equals(old))js("document.querySelector('#settings-metadata').parentElement.querySelector('[role=switch]').click();true");
    }
    @Test public void historyQuotaFailureDoesNotClaimWatched()throws Exception{
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertTrue(context.getPackageName().endsWith(".dev"));
        Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));until("Boolean(document.querySelector('nav'))");
        navigate("Медиатека");until("[...document.querySelectorAll('button strong')].some(b=>/Sintel/i.test(b.textContent))");
        js("[...document.querySelectorAll('button')].find(b=>b.querySelector('strong')&&/Sintel/i.test(b.textContent)).click();true");
        until("Boolean(document.querySelector('[class*=historyActions] button'))");
        js("window.qaHistory=localStorage.getItem('pirate-cinema-mobile-history');window.qaSet=Storage.prototype.setItem;Storage.prototype.setItem=function(k,v){if(k==='pirate-cinema-mobile-history')throw new DOMException('QA quota','QuotaExceededError');return window.qaSet.call(this,k,v)};[...document.querySelectorAll('[class*=historyActions] button')].find(b=>['Просмотрено','Не просмотрено'].includes(b.textContent.trim())).click();true");
        try{until("Boolean([...document.querySelectorAll('[role=alert]')].find(e=>e.textContent.includes('Не удалось сохранить историю')))");assertEquals("true",js("localStorage.getItem('pirate-cinema-mobile-history')===window.qaHistory"));}
        finally{js("Storage.prototype.setItem=window.qaSet;delete window.qaSet;delete window.qaHistory;true");}
    }
    @Test public void episodeDialogKeepsFocusAwayFromFloatingActions()throws Exception{
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertTrue(context.getPackageName().endsWith(".dev"));
        Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));until("Boolean(document.querySelector('nav'))");
        js("[...document.querySelectorAll('button')].find(b=>['Начать','Get started'].includes(b.textContent.trim()))?.click();true");
        navigate("Медиатека");until("[...document.querySelectorAll('button strong')].some(b=>/Sintel/i.test(b.textContent))");
        js("[...document.querySelectorAll('button')].find(b=>b.querySelector('strong')&&/Sintel/i.test(b.textContent)).click();true");
        until("Boolean(document.activeElement.closest('[role=dialog]'))");
        for(int key:new int[]{20,22,20,21,19,22}){
            instrumentation.sendKeyDownUpSync(key);
            assertEquals("D-pad escaped episode modal","true",js("Boolean(document.activeElement.closest('[role=dialog]'))"));
        }
        js("document.querySelector('[role=dialog] [data-episode-picker]').focus();true");
        instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);
        Thread.sleep(300);
        assertEquals("Selected episode must be marked and focused","true",js("(()=>{const row=document.querySelector('[role=option][aria-selected=true]');return !!row&&row===document.activeElement&&row.textContent.includes('✓')&&getComputedStyle(row).backgroundColor!=='rgba(0, 0, 0, 0)'})()"));
        try(var command=instrumentation.getUiAutomation().executeShellCommand("input keyevent 4")){Thread.sleep(300);}
        assertEquals("true",js("Boolean(document.querySelector('[role=dialog] [data-episode-picker]'))"));
    }
}
