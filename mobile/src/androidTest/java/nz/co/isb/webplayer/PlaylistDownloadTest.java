package nz.co.isb.webplayer;

import android.util.Log;

import org.junit.Test;

import com.isb.webplayer.DownloadPlayListFactory;

import com.isb.webplayer.IPlaylistDownload;
import com.isb.webplayer.OnEventListener;
import com.isb.webplayer.mediacontent;


import java.net.MalformedURLException;
import java.net.URL;

import static android.content.ContentValues.TAG;
import static org.junit.Assert.assertEquals;
import java.util.concurrent.CountDownLatch;

public class PlaylistDownloadTest{
    @Test
    public void DownloadTest() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        String url="http://signage.isb.co.nz/smilhandler.ashx?email=ctvcfsouth@gmail.com";

        // dl = new RemoteDownloadSMILPlaylist(null);
        Log.d(TAG, "Started: ");

        try {
            URL playlist = new URL(url);
            IPlaylistDownload finalDl = DownloadPlayListFactory.downloadPlaylist(url);
            Log.d(TAG, String.valueOf(playlist));
            finalDl.Start(playlist,  new OnEventListener<Integer>(){

                @Override
                public void onSuccess(Integer result) {

                    Log.d(TAG, "onSuccess: ");
                    mediacontent r =finalDl.MediaContentList().get(0);
                    Log.d(TAG, r.url);
                    assertEquals(r.url,"http://signage.isb.co.nz/users/1024724224261237681/image/communitynoticeboard_onehunga.jpg");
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
        catch (MalformedURLException e) {
            Log.d(TAG, e.getMessage());
        }
        latch.await();
        Log.d(TAG,"end of function");
    }

}
