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
public class RutubeNavigationTest {
    private WebView web;
    private static WebView find(View v){if(v instanceof WebView)return (WebView)v;if(v instanceof ViewGroup){var g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
    private String js(String source)throws Exception{var latch=new CountDownLatch(1);String[] result={null};InstrumentationRegistry.getInstrumentation().runOnMainSync(()->web.evaluateJavascript(source,value->{result[0]=value;latch.countDown();}));assertTrue(latch.await(10,TimeUnit.SECONDS));return result[0];}
    private void until(String expression)throws Exception{long end=android.os.SystemClock.elapsedRealtime()+15000;while(android.os.SystemClock.elapsedRealtime()<end){if("true".equals(js(expression)))return;Thread.sleep(150);}fail("UI condition: "+expression+"; requests="+js("window.qaRequests?.map(request=>request.url)"));}
    @Test public void editedQueryRejectsOldPlaylistResponse()throws Exception{
        org.junit.Assume.assumeTrue("Explicit signed-main UI probe","true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget")));
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();assertEquals("com.piratecinema.app",context.getPackageName());
        Activity activity=instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.runOnMainSync(()->web=find(activity.getWindow().getDecorView()));assertNotNull(web);
        until("Boolean(document.querySelector('nav'))");
        js("[...document.querySelectorAll('nav button')].find(b=>b.textContent.trim()==='RuTube').click();true");
        until("Boolean(document.querySelector('input[placeholder*=plst]'))");
        js("const priorQueue=localStorage.getItem('pirate-cinema-mobile-rutube-queue');try{const q=JSON.parse(priorQueue||'[]');if(q.length===1&&q[0].id==='22222222222222222222222222222222'&&q[0].title==='CURRENT-QA')localStorage.removeItem('pirate-cinema-mobile-rutube-queue')}catch{}window.qaRutubeQueue=localStorage.getItem('pirate-cinema-mobile-rutube-queue');const priorVideos=localStorage.getItem('pirate-cinema-mobile-rutube');try{const v=JSON.parse(priorVideos||'[]');if(Array.isArray(v)&&v.some(x=>x.id==='22222222222222222222222222222222'&&x.title==='CURRENT-QA'))localStorage.setItem('pirate-cinema-mobile-rutube',JSON.stringify(v.filter(x=>!(x.id==='22222222222222222222222222222222'&&x.title==='CURRENT-QA'))))}catch{}window.qaRutubeSaved=localStorage.getItem('pirate-cinema-mobile-rutube');window.qaNativePromise=Capacitor.nativePromise;window.qaRequests=[];Capacitor.nativePromise=function(plugin,method,options){if(plugin==='CapacitorHttp'&&method==='get'&&options.url.startsWith('https://rutube.ru/api/'))return new Promise((resolve,reject)=>qaRequests.push({resolve,reject,url:options.url}));return qaNativePromise.apply(this,arguments)};window.qaQuery=value=>{const input=document.querySelector('input[placeholder*=plst]');Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(input,value);input.dispatchEvent(new Event('input',{bubbles:true}))};qaQuery('https://rutube.ru/plst/123/');true");
        try{
            until("!document.querySelector('input[placeholder*=plst]').closest('form').querySelector('button').disabled");
            js("document.querySelector('input[placeholder*=plst]').closest('form').requestSubmit();true");until("qaRequests.length===1");
            js("qaQuery('new search');true");
            until("!document.querySelector('input[placeholder*=plst]').closest('form').querySelector('button').disabled");
            js("qaRequests[0].resolve({status:200,data:{results:[{video_url:'https://rutube.ru/video/11111111111111111111111111111111/',title:'OBSOLETE-QA',duration:30}],has_next:true,next:'/api/playlist/custom/123/videos/?page=2'}});true");
            Thread.sleep(500);assertEquals("Stale playlist leaked into new query","false",js("document.body.textContent.includes('OBSOLETE-QA')"));
            js("document.querySelector('input[placeholder*=plst]').closest('form').requestSubmit();true");until("qaRequests.length===2");
            js("qaRequests[1].resolve({status:200,data:{results:[{video_url:'https://rutube.ru/video/22222222222222222222222222222222/',title:'CURRENT-QA',duration:30}],has_next:false}});true");
            until("document.body.textContent.includes('CURRENT-QA')");
            assertEquals("Search must not offer to save old playlist","false",js("[...document.querySelectorAll('button')].some(b=>b.textContent.includes('play playlist')||b.textContent.includes('123 ('))"));
            js("[...document.querySelectorAll('button')].find(b=>b.querySelector('strong')?.textContent==='CURRENT-QA').click();true");
            until("Boolean(document.querySelector('[role=dialog][aria-modal=true]'))");
            instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
            until("!document.querySelector('[role=dialog][aria-modal=true]')");
            assertEquals("Back must retain RuTube page","true",js("Boolean(document.querySelector('input[placeholder*=plst]'))"));
            js("qaQuery('network retry');true");
            until("!document.querySelector('input[placeholder*=plst]').closest('form').querySelector('button').disabled");
            js("document.querySelector('input[placeholder*=plst]').closest('form').requestSubmit();true");until("qaRequests.some(request=>new URL(request.url).searchParams.get('query')==='network retry')");
            js("qaRequests.find(request=>new URL(request.url).searchParams.get('query')==='network retry').reject(new Error('Unable to resolve host rutube.ru'));true");
            until("document.querySelector('[role=alert]')?.textContent.includes('Проверьте подключение')");
            assertEquals("Raw native error must not leak into Russian UI","false",js("document.body.textContent.includes('Unable to resolve host')"));
        }finally{
            js("[...document.querySelectorAll('nav button')].find(b=>['Главная','Home'].includes(b.textContent.trim())).click();true");
            until("!document.querySelector('input[placeholder*=plst]')");
            js("if(window.qaRutubeQueue===null)localStorage.removeItem('pirate-cinema-mobile-rutube-queue');else localStorage.setItem('pirate-cinema-mobile-rutube-queue',window.qaRutubeQueue);delete window.qaRutubeQueue;if(window.qaRutubeSaved===null)localStorage.removeItem('pirate-cinema-mobile-rutube');else localStorage.setItem('pirate-cinema-mobile-rutube',window.qaRutubeSaved);delete window.qaRutubeSaved;Capacitor.nativePromise=window.qaNativePromise;delete window.qaNativePromise;delete window.qaRequests;delete window.qaQuery;true");}

    }
}
