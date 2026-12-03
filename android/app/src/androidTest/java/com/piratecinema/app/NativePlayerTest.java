package com.piratecinema.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import androidx.media3.common.Player;
import androidx.media3.ui.PlayerView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class NativePlayerTest {
    @Test public void resumePositionSurvivesActivityRecreation() throws Exception {
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();
        org.junit.Assume.assumeTrue(context.getPackageName().endsWith(".dev"));
        Activity activity=instrumentation.startActivitySync(new Intent(context,NativePlayerActivity.class)
            .setData(Uri.fromFile(new java.io.File(context.getExternalFilesDir(null),"fixture.mp4")))
            .putExtra("position",15000L).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        PlayerView[] original={null};
        instrumentation.runOnMainSync(()->{original[0]=find(activity.getWindow().getDecorView());original[0].getPlayer().pause();});
        Thread.sleep(1500);
        instrumentation.runOnMainSync(activity::recreate);
        PlayerView[] restored={null};Activity[] current={null};
        long deadline=SystemClock.elapsedRealtime()+15000;
        while(SystemClock.elapsedRealtime()<deadline){
            instrumentation.runOnMainSync(()->{for(Activity candidate:androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED))if(candidate instanceof NativePlayerActivity&&candidate!=activity){current[0]=candidate;restored[0]=find(candidate.getWindow().getDecorView());}});
            if(restored[0]!=null)break;Thread.sleep(100);
        }
        assertNotNull("Recreated player Activity not resumed",restored[0]);
        Thread.sleep(1000);
        instrumentation.runOnMainSync(()->{
            assertNull("Old surface must release its player",original[0].getPlayer());
            assertTrue("Resume position lost",restored[0].getPlayer().getCurrentPosition()>=15000);
            assertFalse("Paused video must remain paused",restored[0].getPlayer().getPlayWhenReady());
            current[0].finish();
        });
    }
    private static PlayerView find(View view){
        if(view instanceof PlayerView)return (PlayerView)view;
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){PlayerView result=find(group.getChildAt(i));if(result!=null)return result;}}
        return null;
    }
    @Test public void realVideoPauseSeekResumeAndRelease() throws Exception {
        var instrumentation=InstrumentationRegistry.getInstrumentation();
        var context=instrumentation.getTargetContext();
        org.junit.Assume.assumeTrue(context.getPackageName().endsWith(".dev"));
        String source=InstrumentationRegistry.getArguments().getString("source");
        Activity activity=instrumentation.startActivitySync(new Intent(context,NativePlayerActivity.class)
            .setData(source==null?Uri.fromFile(new java.io.File(context.getExternalFilesDir(null),"fixture.mp4")):Uri.parse(source))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        PlayerView[] view={null};Player[] player={null};
        instrumentation.runOnMainSync(()->{view[0]=find(activity.getWindow().getDecorView());assertNotNull(view[0]);player[0]=view[0].getPlayer();});
        long deadline=SystemClock.elapsedRealtime()+60000;
        boolean[] ready={false};
        while(SystemClock.elapsedRealtime()<deadline){instrumentation.runOnMainSync(()->ready[0]=player[0].getPlaybackState()==Player.STATE_READY&&player[0].getCurrentPosition()>1000);if(ready[0])break;Thread.sleep(250);}
        assertTrue("Actual video did not start within 60 seconds",ready[0]);
        instrumentation.runOnMainSync(()->{
            assertTrue("Video dimensions missing",player[0].getVideoSize().width>0);
            var counters=((androidx.media3.exoplayer.ExoPlayer)player[0]).getVideoDecoderCounters();
            assertNotNull(counters);counters.ensureUpdated();assertTrue("No decoded frames rendered",counters.renderedOutputBufferCount>0);
        });
        if("true".equals(InstrumentationRegistry.getArguments().getString("multiaudio"))){
            instrumentation.runOnMainSync(()->{
                int count=0;
                for(var group:player[0].getCurrentTracks().getGroups())if(group.getType()==androidx.media3.common.C.TRACK_TYPE_AUDIO){
                    count+=group.length;
                    if(count>=2)player[0].setTrackSelectionParameters(player[0].getTrackSelectionParameters().buildUpon()
                        .setOverrideForType(new androidx.media3.common.TrackSelectionOverride(group.getMediaTrackGroup(),group.length-1)).build());
                }
                assertTrue("Two audio tracks must be exposed",count>=2);
                assertFalse("Audio selection must be applied",player[0].getTrackSelectionParameters().overrides.isEmpty());
            });
        }
        if("true".equals(InstrumentationRegistry.getArguments().getString("subtitles"))){
            instrumentation.runOnMainSync(()->{
                boolean found=false;
                for(var group:player[0].getCurrentTracks().getGroups())if(group.getType()==androidx.media3.common.C.TRACK_TYPE_TEXT){
                    found=true;player[0].setTrackSelectionParameters(player[0].getTrackSelectionParameters().buildUpon()
                        .setTrackTypeDisabled(androidx.media3.common.C.TRACK_TYPE_TEXT,false)
                        .setOverrideForType(new androidx.media3.common.TrackSelectionOverride(group.getMediaTrackGroup(),0)).build());
                }
                assertTrue("Subtitle track must be exposed",found);
            });
            Thread.sleep(1500);
            instrumentation.runOnMainSync(()->{
                assertFalse("Subtitle text must be decoded",player[0].getCurrentCues().cues.isEmpty());
                player[0].setTrackSelectionParameters(player[0].getTrackSelectionParameters().buildUpon()
                    .setTrackTypeDisabled(androidx.media3.common.C.TRACK_TYPE_TEXT,true).build());
                assertTrue(player[0].getTrackSelectionParameters().disabledTrackTypes.contains(androidx.media3.common.C.TRACK_TYPE_TEXT));
            });
        }
        try(var output=new java.io.FileOutputStream(new java.io.File(context.getExternalFilesDir(null),"native-playing.png"))){
            android.graphics.Bitmap screenshot=instrumentation.getUiAutomation().takeScreenshot();
            assertNotNull(screenshot);screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,output);screenshot.recycle();
        }
        instrumentation.runOnMainSync(()->{assertTrue(player[0].getDuration()>20000);player[0].pause();player[0].seekTo(15000);});
        Thread.sleep(1500);
        instrumentation.runOnMainSync(()->{assertFalse(player[0].isPlaying());assertTrue(Math.abs(player[0].getCurrentPosition()-15000)<1000);player[0].seekTo(5000);player[0].play();});
        Thread.sleep(4000);
        instrumentation.runOnMainSync(()->{assertTrue("Backward seek must resume",player[0].getCurrentPosition()>6000);activity.finish();});
        org.json.JSONObject saved=new org.json.JSONObject(context.getSharedPreferences("native-progress",0).getString("latest","{}"));
        assertTrue("Durable checkpoint must retain actual playback",saved.getLong("positionMs")>6000);
        assertTrue("Durable checkpoint must retain duration",saved.getLong("durationMs")>20000);
        instrumentation.waitForIdleSync();Thread.sleep(500);
        instrumentation.runOnMainSync(()->assertNull("PlayerView must detach on exit",view[0].getPlayer()));
    }
}
