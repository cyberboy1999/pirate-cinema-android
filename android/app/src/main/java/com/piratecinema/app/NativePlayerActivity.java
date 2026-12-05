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
    private androidx.media3.common.TrackSelectionParameters savedTracks;
    private PlayerView view;
    private long position;
    private long duration;
    private boolean completed;
    private boolean playWhenReady=true;
    private boolean fullscreen;
    private boolean requestExternal;
    private android.app.AlertDialog errorDialog;
    private android.app.AlertDialog optionsDialog;
    private android.widget.LinearLayout toolbar;
    private Integer nextEpisode;
    private boolean english;
    private int resizeMode=androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT;
    private final android.os.Handler progressHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable checkpoint=new Runnable(){@Override public void run(){snapshot();if(player!=null)progressHandler.postDelayed(this,5000);}};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        position=state==null?getIntent().getLongExtra("position",0):state.getLong("position");
        playWhenReady=state==null||state.getBoolean("playing",true);
        fullscreen=state!=null&&state.getBoolean("fullscreen");
        english="en".equals(getIntent().getStringExtra("language"));
        if(state!=null){resizeMode=state.getInt("resizeMode",resizeMode);if(state.getBundle("tracks")!=null)savedTracks=androidx.media3.common.TrackSelectionParameters.fromBundle(state.getBundle("tracks"));}
        view=(PlayerView)getLayoutInflater().inflate(R.layout.native_player,null);
        view.setShowSubtitleButton(false);
        // One gear owns episode, audio, subtitles, quality and picture options.
        android.view.View stockSettings=view.findViewById(androidx.media3.ui.R.id.exo_settings);
        if(stockSettings!=null)stockSettings.setVisibility(android.view.View.GONE);
        view.setShowNextButton(false);
        view.setShowPreviousButton(false);
        view.setControllerShowTimeoutMs(4000);
        view.setFullscreenButtonClickListener(this::setFullscreen);
        view.setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING);
        android.widget.FrameLayout root=new android.widget.FrameLayout(this);
        root.addView(view,new android.widget.FrameLayout.LayoutParams(-1,-1));
        toolbar=new android.widget.LinearLayout(this);toolbar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(16),dp(8),dp(8),dp(8));toolbar.setBackgroundColor(0xB008090C);
        android.widget.TextView heading=new android.widget.TextView(this);heading.setText(getIntent().getStringExtra("title"));
        heading.setTextColor(0xFFF5F2EA);heading.setTextSize(18);heading.setSingleLine(true);heading.setEllipsize(android.text.TextUtils.TruncateAt.END);
        toolbar.addView(heading,new android.widget.LinearLayout.LayoutParams(0,dp(48),1));
        android.widget.ImageButton settings=new android.widget.ImageButton(this);settings.setImageResource(android.R.drawable.ic_menu_preferences);
        settings.setColorFilter(0xFFF5C451);settings.setContentDescription(tr("Настройки просмотра","Playback options"));
        settings.setOnClickListener(v->showOptions());toolbar.addView(settings,new android.widget.LinearLayout.LayoutParams(dp(48),dp(48)));
        root.addView(toolbar,new android.widget.FrameLayout.LayoutParams(-1,-2,android.view.Gravity.TOP));
        view.setControllerVisibilityListener((PlayerView.ControllerVisibilityListener)visibility->toolbar.setVisibility(visibility));
        view.setResizeMode(resizeMode);
        setContentView(root);
        setFullscreen(fullscreen);
        if(getIntent().getData()==null)finish();
    }
    private int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
    private String tr(String ru,String en){return english?en:ru;}
    private void showOptions(){
        if(player==null)return;
        dismissOptions();
        optionsDialog=new android.app.AlertDialog.Builder(this).setTitle(tr("Настройки просмотра","Playback options"))
            .setItems(new String[]{tr("Файл / серия","File / episode"),tr("Качество видео","Video quality"),tr("Звуковая дорожка","Audio track"),tr("Субтитры","Subtitles"),tr("Соотношение сторон","Aspect ratio"),tr("Внешний плеер","External player")},(dialog,index)->{
                if(index==0)showEpisodes();else if(index==1)showQuality();else if(index==2)showTracks(C.TRACK_TYPE_AUDIO);else if(index==3)showTracks(C.TRACK_TYPE_TEXT);else if(index==4)showAspect();else{requestExternal=true;finish();}
            }).create();
        optionsDialog.show();
    }
    private void showAspect(){
        dismissOptions();
        int[] modes={androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT,androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL,androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM};
        int selected=0;for(int i=0;i<modes.length;i++)if(modes[i]==resizeMode)selected=i;
        optionsDialog=new android.app.AlertDialog.Builder(this).setTitle(tr("Соотношение сторон","Aspect ratio"))
            .setSingleChoiceItems(new String[]{tr("По размеру экрана","Fit"),tr("Растянуть","Stretch"),tr("Заполнить с обрезкой","Zoom")},selected,(dialog,index)->{resizeMode=modes[index];view.setResizeMode(resizeMode);dialog.dismiss();}).create();
        optionsDialog.show();
    }
    private void showTracks(int type){
        dismissOptions();if(player==null)return;
        boolean text=type==C.TRACK_TYPE_TEXT;
        java.util.ArrayList<String> labels=new java.util.ArrayList<>();
        labels.add(text?tr("Выключены","Off"):tr("Авто","Auto"));
        java.util.ArrayList<androidx.media3.common.TrackSelectionOverride> choices=new java.util.ArrayList<>();
        int selected=0;
        for(var group:player.getCurrentTracks().getGroups())if(group.getType()==type){
            for(int i=0;i<group.length;i++)if(group.isTrackSupported(i)){
                var format=group.getTrackFormat(i);
                String language=format.language==null?tr("Без указания языка","Unknown language"):format.language;
                String name=format.label==null||format.label.isBlank()?language:format.label+" · "+language;
                if(!text&&format.channelCount>0)name+=" · "+format.channelCount+tr(" кан."," ch");
                labels.add(name);choices.add(new androidx.media3.common.TrackSelectionOverride(group.getMediaTrackGroup(),i));
                if(group.isTrackSelected(i))selected=choices.size();
            }
        }
        if(text&&player.getTrackSelectionParameters().disabledTrackTypes.contains(type))selected=0;
        optionsDialog=new android.app.AlertDialog.Builder(this).setTitle(text?tr("Субтитры","Subtitles"):tr("Звуковая дорожка","Audio track"))
            .setSingleChoiceItems(labels.toArray(new String[0]),selected,(dialog,index)->{
                if(player==null)return;
                var builder=player.getTrackSelectionParameters().buildUpon().clearOverridesOfType(type).setTrackTypeDisabled(type,text&&index==0);
                if(index>0)builder.setOverrideForType(choices.get(index-1));
                player.setTrackSelectionParameters(builder.build());dialog.dismiss();
            }).create();
        if(choices.isEmpty())optionsDialog.setMessage(text?tr("В источнике нет поддерживаемых субтитров","This source has no supported subtitles"):tr("В источнике нет поддерживаемых звуковых дорожек","This source has no supported audio tracks"));
        optionsDialog.show();
    }
    private void showQuality(){
        dismissOptions();if(player==null)return;
        java.util.ArrayList<String> labels=new java.util.ArrayList<>();labels.add(tr("Авто","Auto"));
        java.util.ArrayList<androidx.media3.common.TrackSelectionOverride> choices=new java.util.ArrayList<>();
        for(var group:player.getCurrentTracks().getGroups())if(group.getType()==C.TRACK_TYPE_VIDEO){
            for(int i=0;i<group.length;i++)if(group.isTrackSupported(i)&&group.getTrackFormat(i).height>0){
                var format=group.getTrackFormat(i);labels.add(format.height+"p"+(format.bitrate>0?" · "+format.bitrate/1000+" kb/s":""));
                choices.add(new androidx.media3.common.TrackSelectionOverride(group.getMediaTrackGroup(),i));
            }
        }
        if(choices.isEmpty()){android.widget.Toast.makeText(this,tr("Источник не предоставляет варианты качества","This source provides no quality variants"),android.widget.Toast.LENGTH_LONG).show();return;}
        optionsDialog=new android.app.AlertDialog.Builder(this).setTitle(tr("Качество видео","Video quality"))
            .setItems(labels.toArray(new String[0]),(dialog,index)->{if(player==null)return;var builder=player.getTrackSelectionParameters().buildUpon().clearOverridesOfType(C.TRACK_TYPE_VIDEO);if(index>0)builder.setOverrideForType(choices.get(index-1));player.setTrackSelectionParameters(builder.build());}).create();
        optionsDialog.show();
    }
    private void showEpisodes(){
        dismissOptions();org.json.JSONArray entries;
        try{String raw=getIntent().getStringExtra("episodes");entries=raw==null?new org.json.JSONArray():new org.json.JSONArray(raw);}catch(org.json.JSONException error){entries=new org.json.JSONArray();}
        if(entries.length()==0){android.widget.Toast.makeText(this,tr("Других файлов нет","No other files"),android.widget.Toast.LENGTH_SHORT).show();return;}
        String[] names=new String[entries.length()];int[] ids=new int[entries.length()];int selected=-1;
        for(int i=0;i<entries.length();i++){org.json.JSONObject entry=entries.optJSONObject(i);ids[i]=entry==null?-1:entry.optInt("id",-1);names[i]=entry==null?"—":entry.optString("name","—");if(ids[i]==getIntent().getIntExtra("episodeId",-1))selected=i;}
        optionsDialog=new android.app.AlertDialog.Builder(this).setTitle(tr("Файл / серия","File / episode"))
            .setSingleChoiceItems(names,selected,(dialog,index)->{if(ids[index]>=0&&ids[index]!=getIntent().getIntExtra("episodeId",-1)){nextEpisode=ids[index];finish();}else dialog.dismiss();}).create();
        optionsDialog.show();
    }
    private void dismissOptions(){if(optionsDialog!=null){optionsDialog.dismiss();optionsDialog=null;}}
    private void setFullscreen(boolean enabled){
        fullscreen=enabled;view.setFullscreenButtonState(enabled);
        setRequestedOrientation(enabled?android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE:android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        getWindow().getDecorView().setSystemUiVisibility(enabled
            ? android.view.View.SYSTEM_UI_FLAG_FULLSCREEN|android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            : android.view.View.SYSTEM_UI_FLAG_VISIBLE);
    }
    @Override protected void onStart() {
        super.onStart();
        if(isFinishing())return;
        player=new ExoPlayer.Builder(this).setSeekBackIncrementMs(10_000).setSeekForwardIncrementMs(10_000).build();
        if(savedTracks!=null)player.setTrackSelectionParameters(savedTracks);
        ExoPlayer activePlayer=player;
        player.setAudioAttributes(new AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(),true);
        player.setHandleAudioBecomingNoisy(true);
        view.setPlayer(player);
        player.addListener(new Player.Listener(){
            @Override public void onPlaybackStateChanged(int state){
                if(state==Player.STATE_ENDED){completed=true;finish();}
            }
            @Override public void onPlayerError(PlaybackException error){
                if(player!=activePlayer||isFinishing()||isDestroyed())return;
                dismissError();
                errorDialog=new android.app.AlertDialog.Builder(NativePlayerActivity.this)
                    .setMessage(tr("Ошибка воспроизведения: ","Playback error: ")+error.getErrorCodeName())
                    .setPositiveButton(tr("Повторить","Retry"),(dialog,which)->{if(player==activePlayer&&!isFinishing()){activePlayer.prepare();activePlayer.play();}})
                    .setNeutralButton(tr("Другой плеер","External player"),(dialog,which)->{requestExternal=true;finish();})
                    .setNegativeButton(tr("Назад","Back"),(dialog,which)->finish()).create();
                errorDialog.setOnDismissListener(dialog->{if(errorDialog==dialog)errorDialog=null;});
                errorDialog.show();
            }
            @Override public void onEvents(Player source,Player.Events events){
                if(source.getPlayWhenReady()&&source.getPlaybackState()!=Player.STATE_IDLE&&source.getPlaybackState()!=Player.STATE_ENDED)getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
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
        savedTracks=player.getTrackSelectionParameters();
        position=Math.max(0,player.getCurrentPosition());
        if(player.getDuration()>0)duration=player.getDuration();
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
        Intent result=new Intent().putExtra("positionMs",position).putExtra("durationMs",duration).putExtra("completed",completed).putExtra("requestExternal",requestExternal);
        if(nextEpisode!=null)result.putExtra("nextEpisodeId",nextEpisode);
        setResult(RESULT_OK,result);
    }
    private void dismissError(){if(errorDialog!=null){errorDialog.dismiss();errorDialog=null;}}
    private void releasePlayer(){dismissError();dismissOptions();progressHandler.removeCallbacks(checkpoint);if(view!=null)view.setPlayer(null);if(player!=null){player.release();player=null;}getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);}
    @Override public void finish(){snapshot();releasePlayer();super.finish();}
    @Override protected void onSaveInstanceState(Bundle out){snapshot();out.putLong("position",position);out.putBoolean("playing",playWhenReady);out.putBoolean("fullscreen",fullscreen);out.putInt("resizeMode",resizeMode);if(savedTracks!=null)out.putBundle("tracks",savedTracks.toBundle());super.onSaveInstanceState(out);}
    @Override protected void onStop(){snapshot();releasePlayer();super.onStop();}
    @Override protected void onDestroy(){releasePlayer();super.onDestroy();}
}
