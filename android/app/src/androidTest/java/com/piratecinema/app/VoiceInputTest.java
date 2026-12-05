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
public class VoiceInputTest {
    private WebView web;
    private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
    private String js(String source)throws Exception{var latch=new CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue(latch.await(10,TimeUnit.SECONDS));return result[0];}
    private void until(String expression)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+15000;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("UI condition: "+expression);}
    @Test public void directSystemRecognizerStaysInAppAndCancels()throws Exception{
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertTrue(context.getPackageName().endsWith(".dev"));
        Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);
        until("Boolean(document.querySelector('nav'))");
        js("[...document.querySelectorAll('button')].find(b=>['Начать','Get started'].includes(b.textContent.trim()))?.click();[...document.querySelectorAll('nav button')].find(b=>b.textContent.trim()==='Поиск').click();true");
        until("Boolean(document.querySelector('[aria-label=\"Голосовой поиск\"]'))");
        String before=js("document.querySelector('form input').value");
        js("document.querySelector('[aria-label=\"Голосовой поиск\"]').focus();true");
        instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_DPAD_CENTER);
        until("Boolean(document.querySelector('[aria-label=\"Отменить голосовой ввод\"]'))");
        Thread.sleep(500);
        assertTrue("Direct speech recognition must stay inside the app",activity.hasWindowFocus());
        js("document.querySelector('[aria-label=\"Отменить голосовой ввод\"]').click();true");
        until("Boolean(document.querySelector('[aria-label=\"Голосовой поиск\"]'))");
        assertEquals(before,js("document.querySelector('form input').value"));
    }
}
