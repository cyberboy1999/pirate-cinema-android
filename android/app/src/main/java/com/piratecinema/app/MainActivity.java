package com.piratecinema.app;

import android.os.Bundle;
import android.os.SystemClock;
import android.app.UiModeManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import androidx.activity.OnBackPressedCallback;
import androidx.core.splashscreen.SplashScreen;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        long splashStarted=SystemClock.uptimeMillis();
        SplashScreen splash=SplashScreen.installSplashScreen(this);
        splash.setKeepOnScreenCondition(()->SystemClock.uptimeMillis()-splashStarted<1200);
        registerPlugin(ExternalPlayerPlugin.class);
        registerPlugin(LibrqbitPlugin.class);
        registerPlugin(MobileStoragePlugin.class);
        registerPlugin(PlatformToolsPlugin.class);
        registerPlugin(TorrentSearchPlugin.class);
        registerPlugin(PlayerScreenPlugin.class);
        registerPlugin(VoiceInputPlugin.class);
        super.onCreate(savedInstanceState);
        // Playback screens are opened by the user; torrent preparation may outlive the click gesture.
        bridge.getWebView().getSettings().setMediaPlaybackRequiresUserGesture(false);
        getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true) {
            private boolean handling=false;
            @Override public void handleOnBackPressed() {
                if(handling)return;
                handling=true;
                bridge.getWebView().evaluateJavascript("(()=>{const input=document.activeElement;if(input?.dataset.tvEditing==='true'){input.readOnly=true;delete input.dataset.tvEditing;input.blur();input.focus();return true}if(!document.dispatchEvent(new Event('pirateCinemaBack',{bubbles:true,cancelable:true})))return true;if(location.hash==='#player'){history.back();return true}return false})()",value->{
                    if("true".equals(value))bridge.getWebView().postDelayed(()->handling=false,300);
                    else{finishAndRemoveTask();handling=false;}
                });
            }
        });
    }

    @Override
    public void onDestroy() {
        if(isFinishing())stopService(new Intent(this,TorrentService.class));
        super.onDestroy();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        UiModeManager uiMode=(UiModeManager)getSystemService(Context.UI_MODE_SERVICE);
        boolean television=uiMode!=null&&uiMode.getCurrentModeType()==Configuration.UI_MODE_TYPE_TELEVISION;
        setRequestedOrientation(television?ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED:ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    }
}
