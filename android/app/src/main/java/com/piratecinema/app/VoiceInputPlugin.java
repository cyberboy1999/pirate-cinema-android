package com.piratecinema.app;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.*;
import com.getcapacitor.*;
import com.getcapacitor.annotation.*;

@CapacitorPlugin(name="VoiceInput",permissions={@Permission(alias="microphone",strings={Manifest.permission.RECORD_AUDIO})})
public class VoiceInputPlugin extends Plugin {
    private SpeechRecognizer recognizer;
    private PluginCall pending;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable timeout=()->finish(null,"Распознавание не ответило / Speech recognition timed out");
    @PluginMethod public void recognize(PluginCall call){getActivity().runOnUiThread(()->{
        if(pending!=null){call.reject("Голосовой ввод уже запущен / Already listening");return;}
        pending=call;
        if(getPermissionState("microphone")!=PermissionState.GRANTED)requestPermissionForAlias("microphone",call,"microphonePermission");
        else begin(call);
    });}
    @PermissionCallback private void microphonePermission(PluginCall call){getActivity().runOnUiThread(()->{
        if(pending!=call)return;
        if(getPermissionState("microphone")==PermissionState.GRANTED)begin(call);
        else finish(null,"Разрешите доступ к микрофону / Microphone permission is required");
    });}
    private void begin(PluginCall call){
        if(!SpeechRecognizer.isRecognitionAvailable(getContext())){finish(null,"Системная служба распознавания недоступна / System speech recognition unavailable");return;}
        try{
            recognizer=SpeechRecognizer.createSpeechRecognizer(getContext());
            recognizer.setRecognitionListener(new RecognitionListener(){
                public void onReadyForSpeech(Bundle p){}
                public void onBeginningOfSpeech(){}
                public void onRmsChanged(float rms){}
                public void onBufferReceived(byte[] buffer){}
                public void onEndOfSpeech(){}
                public void onPartialResults(Bundle p){}
                public void onEvent(int type,Bundle p){}
                public void onError(int code){if(pending!=call)return;finish(null,errorText(code));}
                public void onResults(Bundle result){if(pending!=call)return;var matches=result.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);String text=matches==null||matches.isEmpty()||matches.get(0)==null?"":matches.get(0).trim();JSObject value=new JSObject();value.put("text",text.length()>300?text.substring(0,300):text);finish(value,null);}
            });
            Intent intent=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en".equals(call.getString("language"))?"en-US":"ru-RU")
                .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);
            handler.postDelayed(timeout,30000);recognizer.startListening(intent);
        }catch(RuntimeException error){finish(null,"Не удалось включить микрофон / Unable to start speech recognition");}
    }
    static String errorText(int code){return switch(code){
        case SpeechRecognizer.ERROR_AUDIO -> "Микрофон недоступен / Microphone unavailable";
        case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Нет доступа к микрофону / Microphone permission denied";
        case SpeechRecognizer.ERROR_NO_MATCH,SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Речь не распознана. Попробуйте ещё раз / No speech recognized. Try again";
        case SpeechRecognizer.ERROR_NETWORK,SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Нет соединения со службой распознавания / Speech service network error";
        default -> "Ошибка системного распознавания / System speech error: "+code;
    };}
    private void finish(JSObject value,String error){
        PluginCall call=pending;pending=null;handler.removeCallbacks(timeout);
        if(recognizer!=null){SpeechRecognizer old=recognizer;recognizer=null;old.cancel();old.destroy();}
        if(call!=null){if(error!=null)call.reject(error);else call.resolve(value==null?new JSObject().put("cancelled",true):value);}
    }
    @PluginMethod public void cancel(PluginCall call){getActivity().runOnUiThread(()->{finish(null,null);call.resolve();});}
    @Override protected void handleOnStop(){if(recognizer!=null)finish(null,null);}
    @Override protected void handleOnDestroy(){finish(null,null);}
}
