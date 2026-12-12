package com.piratecinema.app;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
/** Diagnostic recorder: endpoint failures are recorded, not asserted as successful connectivity. */
@RunWith(AndroidJUnit4.class)
public class CellularDiagnosticsTest {
 private void shell(String command)throws Exception{try(var input=new android.os.ParcelFileDescriptor.AutoCloseInputStream(InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(command))){input.readAllBytes();}}
 @Test public void diagnoseBoundCellularEndpoints()throws Exception{
  org.junit.Assume.assumeTrue("Explicit USB physical-network diagnostic only","true".equals(InstrumentationRegistry.getArguments().getString("physicalNetworkProbe")));
  var c=InstrumentationRegistry.getInstrumentation().getTargetContext();var cm=c.getSystemService(android.net.ConnectivityManager.class);
  var initial=cm.getNetworkCapabilities(cm.getActiveNetwork());assertNotNull(initial);assertTrue(initial.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI));
  var results=new org.json.JSONArray();
  try{
   shell("svc wifi disable");android.net.Network mobile=null;long end=android.os.SystemClock.elapsedRealtime()+60000;
   while(android.os.SystemClock.elapsedRealtime()<end){var candidate=cm.getActiveNetwork();var caps=cm.getNetworkCapabilities(candidate);if(caps!=null&&caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR)&&caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED)){mobile=candidate;break;}Thread.sleep(150);}
   assertNotNull("Validated cellular network unavailable",mobile);
   for(int round=0;round<2;round++)for(String url:new String[]{"https://api.github.com/zen","https://rutube.ru/","https://v3-cinemeta.strem.io/meta/movie/tt0133093.json"}){
    var result=new org.json.JSONObject();result.put("round",round);result.put("host",new java.net.URL(url).getHost());long began=android.os.SystemClock.elapsedRealtime();
    try{result.put("dnsCount",mobile.getAllByName(new java.net.URL(url).getHost()).length);var request=(java.net.HttpURLConnection)mobile.openConnection(new java.net.URL(url));request.setUseCaches(false);request.setConnectTimeout(10000);request.setReadTimeout(10000);try{result.put("http",request.getResponseCode());}finally{request.disconnect();}}catch(Exception error){result.put("error",error.getClass().getSimpleName());}
    result.put("elapsedMs",android.os.SystemClock.elapsedRealtime()-began);results.put(result);System.out.println("CELL_DIAGNOSTIC "+result);Thread.sleep(1000);
   }
  }finally{shell("svc wifi enable");try(var out=new java.io.FileOutputStream(new java.io.File(c.getExternalFilesDir(null),"qa-cellular-diagnostic.json"))){out.write(results.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}}
 }
}
