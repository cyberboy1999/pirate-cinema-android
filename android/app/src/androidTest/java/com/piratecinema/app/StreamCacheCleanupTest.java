package com.piratecinema.app;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class StreamCacheCleanupTest{
 @Test public void removesOnlyStreamPayloadAndRejectsEscapingSymlink()throws Exception{
  var base=InstrumentationRegistry.getInstrumentation().getTargetContext();
  var directory=new java.io.File(base.getCacheDir(),"cleanup-test");assertTrue(directory.isDirectory()||directory.mkdirs());
  var scoped=new android.content.ContextWrapper(base){@Override public java.io.File getCacheDir(){return directory;}};
  var root=new java.io.File(directory,"librqbit-stream");assertTrue(root.mkdirs());
  var payload=new java.io.File(root,"payload");try(var out=new java.io.FileOutputStream(payload)){out.write(new byte[4096]);}
  var preserved=new java.io.File(directory,"history-marker");try(var out=new java.io.FileOutputStream(preserved)){out.write(7);}
  LibrqbitPlugin.clearStreamCache(scoped);assertFalse(root.exists());assertTrue(preserved.isFile());
  assertTrue(root.mkdir());var link=new java.io.File(root,"escape");android.system.Os.symlink(preserved.getAbsolutePath(),link.getAbsolutePath());
  try{LibrqbitPlugin.clearStreamCache(scoped);fail("Escaping link must be rejected");}catch(java.io.IOException expected){}
  assertTrue(preserved.isFile());assertTrue(link.delete());assertTrue(root.delete());assertTrue(preserved.delete());assertTrue(directory.delete());
 }
}
