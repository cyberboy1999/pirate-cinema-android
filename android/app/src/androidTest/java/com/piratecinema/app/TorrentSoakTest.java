package com.piratecinema.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Opt-in actual Media3 playback and resource sampling; no WebView surrogate. */
@RunWith(AndroidJUnit4.class)
@androidx.annotation.OptIn(markerClass = androidx.media3.common.util.UnstableApi.class)
public class TorrentSoakTest {
    private static PlayerView find(View view){if(view instanceof PlayerView)return (PlayerView)view;if(view instanceof ViewGroup){var g=(ViewGroup)view;for(int i=0;i<g.getChildCount();i++){var found=find(g.getChildAt(i));if(found!=null)return found;}}return null;}
    private static int request(String method,String path) throws Exception {
        var connection=(HttpURLConnection)new URL("http://127.0.0.1:3030"+path).openConnection();
        connection.setRequestMethod(method);connection.setConnectTimeout(2000);connection.setReadTimeout(3000);
        try{return connection.getResponseCode();}finally{connection.disconnect();}
    }
    @Test public void realPlaybackTwentyMinutes() throws Exception {
        var instrumentation=InstrumentationRegistry.getInstrumentation();var args=InstrumentationRegistry.getArguments();var context=instrumentation.getTargetContext();
        org.junit.Assume.assumeTrue("Explicit opt-in only","true".equals(args.getString("soak")));
        assertTrue("Never run against user profile",context.getPackageName().endsWith(".dev")||context.getPackageName().endsWith(".qa"));
        String source=args.getString("source");Uri uri=source==null?Uri.fromFile(new File(context.getExternalFilesDir(null),"fixture.mp4")):Uri.parse(source);
        if("127.0.0.1".equals(uri.getHost())&&uri.getPort()==3030){
            instrumentation.startActivitySync(new Intent(context,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            long deadline=SystemClock.elapsedRealtime()+20000;boolean running=false;
            while(SystemClock.elapsedRealtime()<deadline){try{running=request("GET","/")==200;if(running)break;}catch(Exception ignored){}Thread.sleep(200);}
            assertTrue("Owned loopback engine unavailable",running);
            int status=request("POST","/torrents/"+uri.getPathSegments().get(1)+"/start");assertTrue("Resume HTTP "+status,status==200||status==400);
        }
        Activity activity=instrumentation.startActivitySync(new Intent(context,NativePlayerActivity.class).setData(uri).putExtra("title","Native QA soak").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        ExoPlayer[] player={null};instrumentation.runOnMainSync(()->{var v=find(activity.getWindow().getDecorView());assertNotNull(v);player[0]=(ExoPlayer)v.getPlayer();player[0].setRepeatMode(Player.REPEAT_MODE_ONE);player[0].setVolume(0);});
        long start=SystemClock.elapsedRealtime();boolean[] ready={false};
        try {
            while(SystemClock.elapsedRealtime()-start<90000&&!ready[0]){instrumentation.runOnMainSync(()->{var counters=player[0].getVideoDecoderCounters();if(counters!=null)counters.ensureUpdated();ready[0]=player[0].getPlayerError()==null&&player[0].getVideoSize().width>0&&counters!=null&&counters.renderedOutputBufferCount>0;});if(!ready[0])Thread.sleep(250);}
            assertTrue("No rendered video within 90 seconds",ready[0]);System.out.println("SOAK firstFrameMs="+(SystemClock.elapsedRealtime()-start));
            long began=SystemClock.elapsedRealtime(),end=began+20*60*1000,lastFrameAt=began,peakPss=0;
            long previousCpu=android.os.Process.getElapsedCpuTime(),previousWall=began;int previousFrames=-1;double previousPosition=-1,totalPlayback=0;
            while(SystemClock.elapsedRealtime()<end){
                double[] s=new double[4];String[] error={null};
                instrumentation.runOnMainSync(()->{var p1=player[0];var c=p1.getVideoDecoderCounters();if(c!=null)c.ensureUpdated();s[0]=p1.getCurrentPosition()/1000.0;s[1]=p1.getDuration()/1000.0;s[2]=c==null?0:c.renderedOutputBufferCount;s[3]=p1.getVideoSize().width;error[0]=p1.getPlayerError()==null?null:p1.getPlayerError().getErrorCodeName();assertTrue("Playback unexpectedly paused",p1.getPlayWhenReady());});
                assertNull("Native playback error",error[0]);assertTrue("Video dimensions lost",s[3]>0);
                long now=SystemClock.elapsedRealtime();int frames=(int)s[2];if(frames!=previousFrames)lastFrameAt=now;assertTrue("No rendered frame progress for 60 seconds",now-lastFrameAt<60000);previousFrames=frames;
                if(previousPosition>=0)totalPlayback+=s[0]>=previousPosition?s[0]-previousPosition:Math.max(0,s[1]-previousPosition)+s[0];previousPosition=s[0];
                peakPss=Math.max(peakPss,android.os.Debug.getPss());assertTrue("PSS exceeded 512 MiB",peakPss<512*1024);
                long cpu=android.os.Process.getElapsedCpuTime();double cpuPercent=100.0*(cpu-previousCpu)/Math.max(1,now-previousWall);previousCpu=cpu;previousWall=now;
                var cache=new File(context.getCacheDir(),"librqbit-stream");long allocated=TorrentService.allocated(cache,cache.getCanonicalPath()+File.separator);
                assertTrue("Payload exceeds 384 MiB + 8 MiB accounting margin",allocated<=392L*1024*1024);
                System.out.println("SOAK elapsedSec="+(now-began)/1000+" positionSec="+s[0]+" frames="+frames+" totalPlaybackSec="+totalPlayback+" pssKiB="+android.os.Debug.getPss()+" peakPssKiB="+peakPss+" cpuPercent="+cpuPercent+" allocatedBytes="+allocated);
                Thread.sleep(Math.min(30000,Math.max(1,end-SystemClock.elapsedRealtime())));
            }
            assertTrue("Less than 19 minutes of real timeline progress",totalPlayback>=1140);System.out.println("PASS native 20-minute playback; peakPssKiB="+peakPss+" totalPlaybackSec="+totalPlayback);
        }finally{instrumentation.runOnMainSync(activity::finish);}
    }
}
