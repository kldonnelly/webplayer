package nz.co.isb.webplayer;

import android.content.Context;
import android.util.Log;

import org.junit.FixMethodOrder;
import org.junit.Test;

import com.isb.webplayer.DownloadPlayListFactory;

import com.isb.webplayer.IConnect;
import com.isb.webplayer.IConnectPlaylist;
import com.isb.webplayer.IPlaylist;
import com.isb.webplayer.IPlaylistDownload;
import com.isb.webplayer.OnEventListener;
import com.isb.webplayer.mediacontent;


import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

import static android.content.ContentValues.TAG;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ApplicationProvider;
import java.util.concurrent.CountDownLatch;
import com.google.gson.Gson;

import org.junit.runners.MethodSorters;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class PlaylistDownloadTest{

    static mediacontent r;
    @Test
    public void DownloadTest() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);

        DownloadPlayListFactory.init();

        Context con = ApplicationProvider.getApplicationContext();
        File f= con.getFilesDir();

        String url="http://signage.isb.co.nz/smilhandler.ashx?email=ctvcfsouth@gmail.com";

        // dl = new RemoteDownloadSMILPlaylist(null);
        Log.d(TAG, "Started: ");

        try {

            URL playlist = new URL(url);
            long startTime = System.nanoTime();

            IConnectPlaylist finalDl = DownloadPlayListFactory.downloadPlaylist(url);

            Log.d(TAG, String.valueOf(playlist));
            finalDl.Connect(url,  new OnEventListener<Integer>(){

                @Override
                public void onSuccess(Integer result) {
                    long endTime = System.nanoTime();
                    long durationInMillis = (endTime - startTime) / 1_000_000;
                    Log.d(TAG, "getInputStream took: " + durationInMillis + " ms");
                    Log.d(TAG, "onSuccess: ");
                    r =finalDl.MediaContentList().get(0);
                    Log.d(TAG, r.url);
                    assertEquals(r.url,"http://signage.isb.co.nz/users/1024724224261237681/image/communitynoticeboard_onehunga.jpg");
                    finalDl.SaveDocument(f.getAbsolutePath());
                    latch.countDown();
                }

                @Override
                public void onFailure(Exception e) {
                    Log.d(TAG, "onFailure: ");
                    assertEquals(1,0);
                    latch.countDown();
                }
            });
        }
        catch (Exception e) {
            Log.d(TAG, e.getMessage());
        }
        latch.await();
        Log.d(TAG,"end of function");
    }

    @Test

    public void JsonTest(){
        Log.d(TAG, "jsonString");
        Gson gson = new Gson();
        String jsonString = gson.toJson(r);
        Log.d(TAG, jsonString);
        assertTrue(jsonString.length() > 100);
    }

}
