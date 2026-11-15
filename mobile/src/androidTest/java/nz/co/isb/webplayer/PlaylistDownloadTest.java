package nz.co.isb.webplayer;

import android.util.Log;

import org.junit.Test;

import com.isb.webplayer.DownloadPlayListFactory;
import com.isb.webplayer.IPlaylistDownload;
import com.isb.webplayer.OnEventListener;


import java.net.MalformedURLException;
import java.net.URL;

import static android.content.ContentValues.TAG;

public class PlaylistDownloadTest{
    @Test
    public void DownloadTest(){

        String url="http://signage.isb.co.nz/smilhandler.ashx?email=ctvcfsouth@gmail.com";

        // dl = new RemoteDownloadSMILPlaylist(null);


        try {
            URL playlist = new URL(url);
            IPlaylistDownload finalDl = DownloadPlayListFactory.downloadPlaylist(url);
            finalDl.Start(playlist,  new OnEventListener<Integer>(){

                @Override
                public void onSuccess(Integer result) {

                    Log.d(TAG, "onSuccess: "+ finalDl.MediaContentList().get(0));
                }

                @Override
                public void onFailure(Exception e) {

                }
            });
        }
        catch (MalformedURLException e) {

        }
    }
}
