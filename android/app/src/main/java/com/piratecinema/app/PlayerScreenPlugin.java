package com.piratecinema.app;

import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name="PlayerScreen")
public class PlayerScreenPlugin extends Plugin {
    private int previous=ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
    private int previousPhysical=ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
    private boolean landscapeForced=false;
    private android.webkit.WebView insetView;
    private String previousInsets="";
    private final android.view.ViewTreeObserver.OnGlobalLayoutListener insetLayout=this::updateInsets;
    private void updateInsets(){
        if(!landscapeForced||insetView==null||!insetView.isAttachedToWindow())return;
        var visible=new android.graphics.Rect();int[] origin=new int[2];
        insetView.getWindowVisibleDisplayFrame(visible);insetView.getLocationOnScreen(origin);
        if(visible.isEmpty())return;
        int left=Math.max(0,visible.left-origin[0]),right=Math.max(0,origin[0]+insetView.getWidth()-visible.right);
        int top=Math.max(0,visible.top-origin[1]),bottom=Math.max(0,origin[1]+insetView.getHeight()-visible.bottom);
        String values=left+","+right+","+top+","+bottom;if(values.equals(previousInsets))return;previousInsets=values;
        insetView.evaluateJavascript("(()=>{const root=document.documentElement,d=devicePixelRatio||1;for(const [side,value] of Object.entries({left:"+left+",right:"+right+",top:"+top+",bottom:"+bottom+"}))root.style.setProperty('--player-window-inset-'+side,value/d+'px')})()",null);
    }
    private void stopWatchingInsets(){
        if(insetView!=null&&insetView.getViewTreeObserver().isAlive())insetView.getViewTreeObserver().removeOnGlobalLayoutListener(insetLayout);
        insetView=null;previousInsets="";
    }
    private void watchInsets(){
        stopWatchingInsets();insetView=getBridge().getWebView();
        insetView.getViewTreeObserver().addOnGlobalLayoutListener(insetLayout);updateInsets();
    }
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable restoreRequested=()->{if(!landscapeForced)getActivity().setRequestedOrientation(previous);};
    private final Runnable restoreOrientation=()->{
        if(!landscapeForced)return;
        landscapeForced=false;
        stopWatchingInsets();
        getActivity().setRequestedOrientation(previousPhysical);
        handler.postDelayed(restoreRequested,500);
    };

    @PluginMethod
    public void landscape(PluginCall call) {
        getActivity().runOnUiThread(()->{
            handler.removeCallbacks(restoreOrientation);
            handler.removeCallbacks(restoreRequested);
            if (!landscapeForced) {
                previous=getActivity().getRequestedOrientation();
                previousPhysical=getActivity().getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE
                    ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
            }
            landscapeForced=true;
            getActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            watchInsets();
            call.resolve(new JSObject());
        });
    }

    @PluginMethod
    public void restore(PluginCall call) {
        getActivity().runOnUiThread(()->{
            handler.removeCallbacks(restoreOrientation);
            handler.postDelayed(restoreOrientation,100);
            call.resolve(new JSObject());
        });
    }

    @Override
    protected void handleOnDestroy() {
        handler.removeCallbacks(restoreOrientation);
        handler.removeCallbacks(restoreRequested);
        landscapeForced=false;
        stopWatchingInsets();
    }
}
