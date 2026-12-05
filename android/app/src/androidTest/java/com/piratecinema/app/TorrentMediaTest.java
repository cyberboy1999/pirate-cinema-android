package com.piratecinema.app;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class TorrentMediaTest {
    @Test public void storageGuardHonorsReserveAndQuotaAndCountsSparseBlocks() throws Exception {
        assertEquals("",TorrentService.storageWarning(1,1024L*1024*1024,2));
        assertEquals("",TorrentService.storageWarning(1,500L*1024*1024,2));
        assertFalse(TorrentService.storageWarning(2,1024L*1024*1024,2).isEmpty());
        assertFalse(TorrentService.storageWarning(0,127L*1024*1024,1024).isEmpty());
        java.io.File file=java.io.File.createTempFile("owned-sparse-test-",".bin",androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir());
        try{try(java.io.RandomAccessFile stream=new java.io.RandomAccessFile(file,"rw")){stream.setLength(1024L*1024*1024);}assertTrue(TorrentService.allocated(file,file.getParentFile().getCanonicalPath()+java.io.File.separator)<1024*1024);}finally{assertTrue(file.delete());}
    }
    @Test public void externalPlayerWaitsForVerifiedTorrentData() throws Exception {
        JSONObject empty=new JSONObject("{\"progress_bytes\":0,\"live\":{\"download_speed\":{\"human_readable\":\"0.06 MiB/s\"},\"snapshot\":{\"peer_stats\":{\"live\":1}}}}");
        assertFalse(ExternalPlayerPlugin.isPlaybackReady(empty));
        assertTrue(ExternalPlayerPlugin.playbackWaitError(empty).contains("0.06 MiB/s"));
        assertTrue(ExternalPlayerPlugin.isPlaybackReady(new JSONObject("{\"progress_bytes\":4194304}")));
    }
}
