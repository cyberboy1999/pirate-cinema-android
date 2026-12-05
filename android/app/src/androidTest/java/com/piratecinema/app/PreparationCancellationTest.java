package com.piratecinema.app;

import android.net.Uri;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class PreparationCancellationTest {
    @Test public void cancelledSelectionCannotStartAbandonedTorrent() throws Exception {
        var context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext();
        org.junit.Assume.assumeTrue(context.getPackageName().endsWith(".dev"));
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(()->context.stopService(new android.content.Intent(context,TorrentService.class)));
        LibrqbitPlugin.stopOwnedEngine();
        Thread.sleep(1500);
        var selected=new CountDownLatch(1);var release=new CountDownLatch(1);var starts=new AtomicInteger();
        var server=new ServerSocket(3030,4,InetAddress.getByName("127.0.0.1"));server.setSoTimeout(200);
        Thread listener=new Thread(()->{
            while(!server.isClosed())try(var client=server.accept()){
                client.setSoTimeout(3000);var input=new BufferedReader(new InputStreamReader(client.getInputStream(),java.nio.charset.StandardCharsets.US_ASCII));
                String first=input.readLine();int length=0;
                for(String header;(header=input.readLine())!=null&&!header.isEmpty();)if(header.toLowerCase(java.util.Locale.ROOT).startsWith("content-length:"))length=Integer.parseInt(header.substring(15).trim());
                while(length-->0)input.read();
                if(first!=null&&first.contains("/update_only_files")){selected.countDown();release.await(5,TimeUnit.SECONDS);}
                if(first!=null&&first.contains("/start "))starts.incrementAndGet();
                client.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\n{}".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            }catch(SocketTimeoutException ignored){}catch(Exception error){if(server.isClosed())return;}
        },"cancel-test-server");listener.setDaemon(true);listener.start();
        var worker=Executors.newSingleThreadExecutor();var plugin=new ExternalPlayerPlugin();
        try {
            var result=worker.submit(()->{plugin.prepareTorrent(Uri.parse("http://127.0.0.1:3030/torrents/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa/stream/0"),0);return true;});
            assertTrue("Selection request must reach actual HTTP server",selected.await(5,TimeUnit.SECONDS));
            plugin.cancelPreparation();release.countDown();
            try{result.get(3,TimeUnit.SECONDS);fail("Cancelled work must not complete preparation");}
            catch(ExecutionException expected){assertTrue(expected.getCause() instanceof IOException);}
            Thread.sleep(300);assertEquals("Cancelled selection must never start abandoned download",0,starts.get());
        } finally {release.countDown();plugin.cancelPreparation();worker.shutdownNow();server.close();listener.join(1000);}
    }
}
