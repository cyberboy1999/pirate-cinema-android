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
    @Test public void nativeErrorCanReturnExternalFallbackWithResumePosition() throws Exception {
        var context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent=new Intent(context,NativePlayerActivity.class).setData(Uri.fromFile(new java.io.File(context.getExternalFilesDir(null),"missing-fallback.mp4"))).putExtra("position",15000L);
        try(var scenario=androidx.test.core.app.ActivityScenario.<NativePlayerActivity>launchActivityForResult(intent)){
            clickDialogText("Другой плеер");var result=scenario.getResult();assertEquals(Activity.RESULT_OK,result.getResultCode());
            assertTrue(result.getResultData().getBooleanExtra("requestExternal",false));
            assertEquals(15000L,result.getResultData().getLongExtra("positionMs",-1));
            assertFalse(result.getResultData().getBooleanExtra("completed",true));
        }
    }
    @Test public void nativeOptionsSelectAspectAndReturnStableEpisodeId() throws Exception {
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();
        Intent intent=new Intent(context,NativePlayerActivity.class).setData(Uri.fromFile(new java.io.File(context.getExternalFilesDir(null),"fixture.mp4")))
            .putExtra("title","Owned fixture").putExtra("episodeId",7).putExtra("episodes","[{\"id\":7,\"name\":\"Episode one\"},{\"id\":42,\"name\":\"Episode two\"}]");
        try(var scenario=androidx.test.core.app.ActivityScenario.<NativePlayerActivity>launchActivityForResult(intent)){
            scenario.onActivity(activity->{View options=findDescription(activity.getWindow().getDecorView(),"Настройки просмотра");assertNotNull(options);options.performClick();});
            clickDialogText("Соотношение сторон");clickDialogText("Растянуть");
            scenario.recreate();
            scenario.onActivity(activity->{assertEquals(androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL,find(activity.getWindow().getDecorView()).getResizeMode());findDescription(activity.getWindow().getDecorView(),"Настройки просмотра").performClick();});
            clickDialogText("Файл / серия");clickDialogText("Episode two");
            var result=scenario.getResult();assertEquals(Activity.RESULT_OK,result.getResultCode());
            assertEquals(42,result.getResultData().getIntExtra("nextEpisodeId",-1));
            assertFalse(result.getResultData().getBooleanExtra("completed",false));
        }
    }
    @Test public void gearSelectsRealAudioAndSubtitlesAndRestoresSelection() throws Exception {
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();
        assertTrue("Prepare multitrack-fixture.mkv in target external files before this test",new java.io.File(context.getExternalFilesDir(null),"multitrack-fixture.mkv").isFile());
        Intent intent=new Intent(context,NativePlayerActivity.class).setData(Uri.fromFile(new java.io.File(context.getExternalFilesDir(null),"multitrack-fixture.mkv"))).putExtra("title","Owned multitrack fixture");
        try(var scenario=androidx.test.core.app.ActivityScenario.<NativePlayerActivity>launch(intent)){
            long deadline=SystemClock.elapsedRealtime()+15000;boolean[] ready={false};
            while(!ready[0]&&SystemClock.elapsedRealtime()<deadline){scenario.onActivity(activity->{var p=find(activity.getWindow().getDecorView()).getPlayer();ready[0]=p!=null&&p.getCurrentTracks().getGroups().stream().filter(g->g.getType()==androidx.media3.common.C.TRACK_TYPE_AUDIO).count()>=2;});Thread.sleep(100);}
            assertTrue("Actual Matroska audio tracks were not discovered",ready[0]);
            scenario.onActivity(activity->findDescription(activity.getWindow().getDecorView(),"Настройки просмотра").performClick());
            clickDialogText("Звуковая дорожка");clickDialogText("Russian*");
            scenario.onActivity(activity->findDescription(activity.getWindow().getDecorView(),"Настройки просмотра").performClick());
            clickDialogText("Субтитры");clickDialogText("en*");
            scenario.onActivity(activity->{var p=find(activity.getWindow().getDecorView()).getPlayer();assertFalse(p.getTrackSelectionParameters().disabledTrackTypes.contains(androidx.media3.common.C.TRACK_TYPE_TEXT));assertTrue(p.getTrackSelectionParameters().overrides.values().stream().anyMatch(o->o.mediaTrackGroup.type==androidx.media3.common.C.TRACK_TYPE_TEXT));});
            scenario.onActivity(activity->findDescription(activity.getWindow().getDecorView(),"Настройки просмотра").performClick());
            clickDialogText("Субтитры");clickDialogText("Выключены");
            scenario.recreate();
            scenario.onActivity(activity->{var p=find(activity.getWindow().getDecorView()).getPlayer();assertTrue(p.getTrackSelectionParameters().disabledTrackTypes.contains(androidx.media3.common.C.TRACK_TYPE_TEXT));assertTrue(p.getTrackSelectionParameters().overrides.values().stream().anyMatch(o->o.mediaTrackGroup.type==androidx.media3.common.C.TRACK_TYPE_AUDIO&&"Russian".equals(o.mediaTrackGroup.getFormat(o.trackIndices.get(0)).label)));});
        }
    }
    private static View findDescription(View view,String description){
        if(description.contentEquals(view.getContentDescription()==null?"":view.getContentDescription()))return view;
        if(view instanceof ViewGroup){var group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){View result=findDescription(group.getChildAt(i),description);if(result!=null)return result;}}
        return null;
    }
    private static View textView(View view,String text){
        if(view instanceof android.widget.TextView&&(text.endsWith("*")?((android.widget.TextView)view).getText().toString().startsWith(text.substring(0,text.length()-1)):text.contentEquals(((android.widget.TextView)view).getText())))return view;
        if(view instanceof ViewGroup){var group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){View result=textView(group.getChildAt(i),text);if(result!=null)return result;}}
        return null;
    }
    private static void clickDialogText(String text) throws Exception {
        var instrumentation=InstrumentationRegistry.getInstrumentation();boolean[] clicked={false};long end=SystemClock.elapsedRealtime()+5000;
        while(!clicked[0]&&SystemClock.elapsedRealtime()<end){instrumentation.runOnMainSync(()->{for(View root:android.view.inspector.WindowInspector.getGlobalWindowViews()){View choice=textView(root,text);if(choice!=null){
            if(choice.getParent() instanceof android.widget.AdapterView){var list=(android.widget.AdapterView<?>)choice.getParent();int position=list.getPositionForView(choice);clicked[0]=list.performItemClick(choice,position,list.getItemIdAtPosition(position));}
            else clicked[0]=choice.performClick();
            if(clicked[0])break;
        }}});if(!clicked[0])Thread.sleep(100);}
        assertTrue("Dialog item unavailable: "+text,clicked[0]);instrumentation.waitForIdleSync();
    }
    @Test public void errorDialogDetachesWhenActivityStops() throws Exception {
        org.junit.Assume.assumeTrue(android.os.Build.VERSION.SDK_INT>=29);
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();
        try(var scenario=androidx.test.core.app.ActivityScenario.<NativePlayerActivity>launch(new Intent(context,NativePlayerActivity.class)
            .setData(Uri.fromFile(new java.io.File(context.getExternalFilesDir(null),"missing-video.mp4"))))) {
            View[] dialog={null};long deadline=SystemClock.elapsedRealtime()+15000;
            while(dialog[0]==null&&SystemClock.elapsedRealtime()<deadline){
                instrumentation.runOnMainSync(()->{for(View root:android.view.inspector.WindowInspector.getGlobalWindowViews())if(containsText(root,"Повторить"))dialog[0]=root;});
                Thread.sleep(100);
            }
            assertNotNull("Expected actual playback error dialog",dialog[0]);
            scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED);
            instrumentation.runOnMainSync(()->assertFalse("Error dialog must detach onStop",dialog[0].isAttachedToWindow()));
            scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED);
        }
    }
    private static boolean containsText(View view,String text){
        if(view instanceof android.widget.TextView&&text.contentEquals(((android.widget.TextView)view).getText()))return true;
        if(view instanceof ViewGroup){var group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)if(containsText(group.getChildAt(i),text))return true;}
        return false;
    }
    @Test public void resumePositionSurvivesActivityRecreation() throws Exception {
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();
        org.junit.Assume.assumeTrue(context.getPackageName().endsWith(".dev")||("true".equals(InstrumentationRegistry.getArguments().getString("phoneUi"))&&android.os.Build.MODEL.contains("sdk_gphone"))||("true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget"))&&context.getPackageName().equals("com.piratecinema.app")));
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
    @Test public void backgroundReleasesAndResumeRestoresVideo() throws Exception {
        var context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertTrue(new java.io.File(context.getExternalFilesDir(null),"fixture.mp4").isFile());
        Intent intent=new Intent(context,NativePlayerActivity.class).setData(Uri.fromFile(new java.io.File(context.getExternalFilesDir(null),"fixture.mp4"))).putExtra("position",10000L);
        try(var scenario=androidx.test.core.app.ActivityScenario.<NativePlayerActivity>launch(intent)){
            PlayerView[] old={null};
            long deadline=SystemClock.elapsedRealtime()+15000;boolean[] ready={false};
            while(!ready[0]&&SystemClock.elapsedRealtime()<deadline){scenario.onActivity(a->{var p=find(a.getWindow().getDecorView()).getPlayer();ready[0]=p!=null&&p.getPlaybackState()==Player.STATE_READY&&p.getCurrentPosition()>=10000;});Thread.sleep(100);}
            assertTrue("Initial native playback missing",ready[0]);
            scenario.onActivity(a->{old[0]=find(a.getWindow().getDecorView());old[0].getPlayer().pause();});
            scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(()->assertNull("Background surface must release decoder",old[0].getPlayer()));
            scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED);
            ready[0]=false;deadline=SystemClock.elapsedRealtime()+15000;
            while(!ready[0]&&SystemClock.elapsedRealtime()<deadline){scenario.onActivity(a->{var p=find(a.getWindow().getDecorView()).getPlayer();ready[0]=p!=null&&p.getPlaybackState()==Player.STATE_READY;});Thread.sleep(100);}
            assertTrue("Resumed native playback missing",ready[0]);
            scenario.onActivity(a->{var p=find(a.getWindow().getDecorView()).getPlayer();assertTrue("Background position lost",p.getCurrentPosition()>=10000);assertFalse("Paused video restarted",p.getPlayWhenReady());});
        }
    }
    private static PlayerView find(View view){
        if(view instanceof PlayerView)return (PlayerView)view;
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){PlayerView result=find(group.getChildAt(i));if(result!=null)return result;}}
        return null;
    }
    @Test public void realVideoPauseSeekResumeAndRelease() throws Exception {
        var instrumentation=InstrumentationRegistry.getInstrumentation();
        var context=instrumentation.getTargetContext();
        org.junit.Assume.assumeTrue(context.getPackageName().endsWith(".dev")||("true".equals(InstrumentationRegistry.getArguments().getString("phoneUi"))&&android.os.Build.MODEL.contains("sdk_gphone"))||("true".equals(InstrumentationRegistry.getArguments().getString("releaseTarget"))&&context.getPackageName().equals("com.piratecinema.app")));
        String source=InstrumentationRegistry.getArguments().getString("source");
        if(source==null)assertTrue("Prepare fixture.mp4 in target external files before this test",new java.io.File(context.getExternalFilesDir(null),"fixture.mp4").isFile());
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
