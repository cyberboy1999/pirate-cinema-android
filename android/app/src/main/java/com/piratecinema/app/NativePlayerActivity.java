package com.piratecinema.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaMetadata;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

/** Native decoding and controls; the torrent service continues serving loopback Range requests. */
@androidx.annotation.OptIn(markerClass = androidx.media3.common.util.UnstableApi.class)
public class NativePlayerActivity extends Activity {
    private ExoPlayer player;
    private PlayerView view;
    private long position;
    private long duration;
    private boolean completed;
    private boolean playWhenReady=true;
    private final android.os.Handler progressHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable checkpoint=new Runnable(){@Override public void run(){snapshot();if(player!=null)progressHandler.postDelayed(this,5000);}};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        position=state==null?getIntent().getLongExtra("position",0):state.getLong("position");
        playWhenReady=state==null||state.getBoolean("playing",true);
        view=(PlayerView)getLayoutInflater().inflate(R.layout.native_player,null);
        view.setShowSubtitleButton(true);
        view.setShowNextButton(false);
        view.setShowPreviousButton(false);
        view.setControllerShowTimeoutMs(4000);
        view.setFullscreenButtonClickListener(fullscreen->{
            setRequestedOrientation(fullscreen?android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE:android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            getWindow().getDecorView().setSystemUiVisibility(fullscreen
                ? android.view.View.SYSTEM_UI_FLAG_FULLSCREEN|android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                : android.view.View.SYSTEM_UI_FLAG_VISIBLE);
        });
        view.setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING);
        setContentView(view);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    @Override protected void onStart() {
        super.onStart();
        player=new ExoPlayer.Builder(this).setSeekBackIncrementMs(10_000).setSeekForwardIncrementMs(10_000).build();
        player.setAudioAttributes(new AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(),true);
        player.setHandleAudioBecomingNoisy(true);
        view.setPlayer(player);
        player.addListener(new Player.Listener(){
            @Override public void onPlaybackStateChanged(int state){
                if(state==Player.STATE_ENDED){completed=true;finish();}
            }
            @Override public void onPlayerError(PlaybackException error){
                new android.app.AlertDialog.Builder(NativePlayerActivity.this)
                    .setMessage("Ошибка воспроизведения: "+error.getErrorCodeName())
                    .setPositiveButton("Повторить",(dialog,which)->{player.prepare();player.play();})
                    .setNegativeButton("Назад",(dialog,which)->finish()).show();
            }
        });
        player.setMediaItem(new MediaItem.Builder().setUri(getIntent().getData())
            .setMediaMetadata(new MediaMetadata.Builder().setTitle(getIntent().getStringExtra("title")).build()).build());
        player.seekTo(position);
        player.prepare();
        player.setPlayWhenReady(playWhenReady);
        view.requestFocus();
        progressHandler.postDelayed(checkpoint,5000);
    }
    private void snapshot(){
        if(player==null)return;
        position=Math.max(0,player.getCurrentPosition());
        duration=Math.max(0,player.getDuration());
        playWhenReady=player.getPlayWhenReady();
        if(duration>0){
            org.json.JSONObject value=new org.json.JSONObject();
            try{
                value.put("url",getIntent().getDataString());value.put("title",getIntent().getStringExtra("title"));
                value.put("positionMs",position);value.put("durationMs",duration);value.put("completed",completed);
                value.put("updatedAt",System.currentTimeMillis());
                getSharedPreferences("native-progress",MODE_PRIVATE).edit().putString("latest",value.toString()).apply();
            }catch(org.json.JSONException error){android.util.Log.e("NativePlayer","Cannot save progress",error);}
        }
        setResult(RESULT_OK,new Intent().putExtra("positionMs",position).putExtra("durationMs",duration).putExtra("completed",completed));
    }
    private void releasePlayer(){progressHandler.removeCallbacks(checkpoint);view.setPlayer(null);if(player!=null){player.release();player=null;}}
    @Override public void finish(){snapshot();releasePlayer();super.finish();}
    @Override protected void onSaveInstanceState(Bundle out){snapshot();out.putLong("position",position);out.putBoolean("playing",playWhenReady);super.onSaveInstanceState(out);}
    @Override protected void onStop(){snapshot();releasePlayer();super.onStop();}
    @Override protected void onDestroy(){releasePlayer();super.onDestroy();}
}
