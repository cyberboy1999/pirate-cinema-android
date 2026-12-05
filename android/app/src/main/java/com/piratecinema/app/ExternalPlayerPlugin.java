package com.piratecinema.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import androidx.activity.result.ActivityResult;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.json.JSONObject;

@CapacitorPlugin(name = "ExternalPlayer")
public class ExternalPlayerPlugin extends Plugin {
    private final java.util.concurrent.ExecutorService preparationWorker=java.util.concurrent.Executors.newSingleThreadExecutor();
    private final java.util.concurrent.atomic.AtomicLong generation=new java.util.concurrent.atomic.AtomicLong();
    private java.util.concurrent.Future<?> preparation;
    private PluginCall preparingCall;
    private volatile HttpURLConnection preparingConnection;

    synchronized void cancelPreparation(){
        generation.incrementAndGet();
        if(preparation!=null){preparation.cancel(true);preparation=null;}
        HttpURLConnection connection=preparingConnection;if(connection!=null)connection.disconnect();
        if(preparingCall!=null){JSObject result=new JSObject();result.put("ok",false);result.put("cancelled",true);preparingCall.resolve(result);preparingCall=null;}
    }
    @PluginMethod public void cancelPrepare(PluginCall call){cancelPreparation();call.resolve();}
    @Override protected void handleOnDestroy(){cancelPreparation();preparationWorker.shutdownNow();super.handleOnDestroy();}
    @PluginMethod public void clearProgress(PluginCall call){
        getContext().getSharedPreferences("native-progress",0).edit().clear().apply();
        call.resolve();
    }
    @PluginMethod public void recoveredProgress(PluginCall call){
        String saved=getContext().getSharedPreferences("native-progress",0).getString("latest","{}");
        try{call.resolve(new JSObject(saved));}catch(org.json.JSONException error){call.reject("Сохранённая позиция повреждена",error.toString());}
    }
    @PluginMethod public void prepare(PluginCall call){call.getData().put("preferred","prepare");open(call);}
    @PluginMethod
    public synchronized void open(PluginCall call) {
        cancelPreparation();
        long request=generation.get();
        String url = call.getString("url", "");
        Uri uri = Uri.parse(url);
        if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))) {
            call.reject("Разрешены только HTTP(S)-потоки");
            return;
        }

        preparingCall=call;
        if (isLocalTorrent(uri)) {
            preparation=preparationWorker.submit(() -> {
                try {
                    prepareTorrent(uri,request);
                    launchIfCurrent(call,uri,request);
                } catch (Exception error) {
                    synchronized(ExternalPlayerPlugin.this){if(request==generation.get()){preparingCall=null;preparation=null;call.reject("Не удалось запустить раздачу: " + error.getMessage());}}
                }
            });
            return;
        }
        launchIfCurrent(call,uri,request);
    }

    private void launchIfCurrent(PluginCall call,Uri uri,long request){
        android.app.Activity activity=getActivity();
        if(activity==null){synchronized(this){if(request==generation.get()){preparingCall=null;call.reject("Экран приложения закрыт");}}return;}
        activity.runOnUiThread(()->{synchronized(ExternalPlayerPlugin.this){
            if(request!=generation.get())return;
            preparingCall=null;preparation=null;
            if(activity.isFinishing()||activity.isDestroyed()){call.reject("Экран приложения закрыт");return;}
            launch(call,uri);
        }});
    }

    private boolean isLocalTorrent(Uri uri) {
        List<String> parts = uri.getPathSegments();
        return "http".equals(uri.getScheme()) && "127.0.0.1".equals(uri.getHost()) && uri.getPort() == 3030 && parts.size() >= 4
            && "torrents".equals(parts.get(0)) && "stream".equals(parts.get(2))
            && parts.get(1).matches("(?i)[a-f0-9]{40}|[0-9]+") && parts.get(3).matches("[0-9]+");
    }

    private void checkRequest(long request) throws java.io.InterruptedIOException {
        if(request!=generation.get()||Thread.currentThread().isInterrupted())throw new java.io.InterruptedIOException("Playback preparation cancelled");
    }
    void prepareTorrent(Uri uri,long request) throws Exception {
        checkRequest(request);
        if (!TorrentService.storageWarning.isEmpty()) throw new IllegalStateException(TorrentService.storageWarning);
        List<String> parts = uri.getPathSegments();
        String base = "http://127.0.0.1:3030/torrents/" + parts.get(1);
        int selection = post(base + "/update_only_files", "{\"only_files\":[" + Integer.parseInt(parts.get(3)) + "]}", "application/json");
        checkRequest(request);
        if (selection == 400 && !isLive(base)) throw new IllegalStateException("librqbit rejected file selection");
        int start = post(base + "/start", "", "text/plain");
        checkRequest(request);
        if (start == 400 && !isLive(base)) throw new IllegalStateException("librqbit rejected start");
        waitForPeer(base,request);
    }

    private void waitForPeer(String base,long request) throws Exception {
        long deadline = android.os.SystemClock.elapsedRealtime() + 30_000;
        JSONObject stats = null;
        do {
            checkRequest(request);
            stats = json(base + "/stats/v1");
            checkRequest(request);
            if (isPlaybackReady(stats)) return;
            Thread.sleep(1_000);
        } while (android.os.SystemClock.elapsedRealtime() < deadline);
        throw new IllegalStateException(playbackWaitError(stats));
    }

    static boolean isPlaybackReady(JSONObject stats) {
        return stats != null && (stats.optBoolean("finished", false) || stats.optLong("progress_bytes", 0) > 0);
    }

    static String playbackWaitError(JSONObject stats) {
        JSONObject live = stats == null ? null : stats.optJSONObject("live");
        JSONObject snapshot = live == null ? null : live.optJSONObject("snapshot");
        JSONObject peers = snapshot == null ? null : snapshot.optJSONObject("peer_stats");
        JSONObject speed = live == null ? null : live.optJSONObject("download_speed");
        int count = peers == null ? 0 : peers.optInt("live", 0);
        String rate = speed == null ? "0.00 MiB/s" : speed.optString("human_readable", "0.00 MiB/s");
        return count == 0
            ? "Нет доступных пиров. Выберите другую раздачу или повторите позже"
            : "Пиры слишком медленные: буфер не получен за 30 с (" + count + ", " + rate + "). Выберите другую раздачу";
    }

    private int post(String target, String body, String contentType) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(target).openConnection();
        preparingConnection=connection;
        try {
            if(Thread.currentThread().isInterrupted())throw new java.io.InterruptedIOException();
            connection.setConnectTimeout(5_000);
            connection.setReadTimeout(10_000);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", contentType);
            connection.setDoOutput(true);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body.getBytes(StandardCharsets.UTF_8));
            }
            int status = connection.getResponseCode();
            if ((status < 200 || status >= 300) && status != 400) throw new IllegalStateException("librqbit HTTP " + status);
            return status;
        } finally {
            connection.disconnect();
            if(preparingConnection==connection)preparingConnection=null;
        }
    }

    private boolean isLive(String base) throws Exception {
        JSONObject stats = json(base + "/stats/v1");
        return "live".equals(stats.optString("state")) || stats.optBoolean("finished", false);
    }

    private JSONObject json(String target) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(target).openConnection();
        preparingConnection=connection;
        try {
            if(Thread.currentThread().isInterrupted())throw new java.io.InterruptedIOException();
            connection.setConnectTimeout(5_000);
            connection.setReadTimeout(5_000);
            if (connection.getResponseCode() != 200) throw new IllegalStateException("librqbit HTTP " + connection.getResponseCode());
            StringBuilder json = new StringBuilder();
            try (BufferedReader input = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                for (String line; (line = input.readLine()) != null;) json.append(line);
            }
            return new JSONObject(json.toString());
        } finally {
            connection.disconnect();
            if(preparingConnection==connection)preparingConnection=null;
        }
    }

    private void launch(PluginCall call, Uri uri) {
        if("prepare".equals(call.getString("preferred"))){JSObject value=new JSObject();value.put("ok",true);value.put("url",uri.toString());call.resolve(value);return;}
        if ("internal".equals(call.getString("preferred", "system"))) {
            Intent nativeIntent=new Intent(getActivity(),NativePlayerActivity.class).setData(uri);
            Double position=call.getDouble("positionMs",0.0);
            nativeIntent.putExtra("position",Math.max(0L,position.longValue()));
            nativeIntent.putExtra("title",call.getString("title","Pirate Cinema"));
            nativeIntent.putExtra("language",call.getString("language","ru"));
            nativeIntent.putExtra("episodeId",call.getInt("episodeId",-1));
            if(call.getArray("episodes")!=null)nativeIntent.putExtra("episodes",call.getArray("episodes").toString());
            startActivityForResult(call,nativeIntent,"nativeResult");
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW).setDataAndType(uri, "video/*");
        intent.addCategory(Intent.CATEGORY_BROWSABLE);
        intent.putExtra("title", call.getString("title", "Pirate Cinema"));
        Integer position = call.getInt("positionMs", 0);
        if (position != null && position > 0) intent.putExtra("position", position);
        try {
            startActivityForResult(call, Intent.createChooser(intent, "Открыть с помощью"), "playerResult");
        } catch (ActivityNotFoundException | SecurityException error) {
            call.reject("На устройстве нет подходящего видеоплеера");
        }
    }

    @ActivityCallback
    private void nativeResult(PluginCall call, ActivityResult result) {
        if(call==null)return;
        Intent data=result.getData();
        JSObject value=new JSObject();
        value.put("ok",result.getResultCode()==Activity.RESULT_OK);
        if(data!=null){value.put("positionMs",data.getLongExtra("positionMs",0));value.put("durationMs",data.getLongExtra("durationMs",0));value.put("completed",data.getBooleanExtra("completed",false));value.put("requestExternal",data.getBooleanExtra("requestExternal",false));}
        if(data!=null&&data.hasExtra("nextEpisodeId"))value.put("nextEpisodeId",data.getIntExtra("nextEpisodeId",-1));
        call.resolve(value);
    }
    @ActivityCallback
    private void playerResult(PluginCall call, ActivityResult activityResult) {
        if (call == null) return;
        Intent data = activityResult.getData();
        JSObject result = new JSObject();
        result.put("ok", activityResult.getResultCode() == Activity.RESULT_OK);
        if (data != null && data.hasExtra("position")) result.put("positionMs", Math.max(0, data.getIntExtra("position", 0)));
        if (data != null && data.hasExtra("duration")) result.put("durationMs", Math.max(0, data.getIntExtra("duration", 0)));
        // RESULT_OK alone does not mean the user watched the file to the end.
        boolean completed = false;
        if (data != null && data.hasExtra("position") && data.hasExtra("duration")) {
            long position = Math.max(0, data.getIntExtra("position", 0));
            long duration = Math.max(0, data.getIntExtra("duration", 0));
            completed = duration > 0 && position >= duration - Math.min(30_000L, duration / 20);
        }
        result.put("completed", completed);
        call.resolve(result);
    }
}
