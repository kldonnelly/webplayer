package com.isb.webplayer;
import static android.content.ContentValues.TAG;

import android.util.Log;

import java.net.URL;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;



class RemoteDownloadJSONPlaylist implements IPlaylistDownload{

    @Override
    public void init(String dir) {

    }

    @Override
    public void ExpireTime(Date expiretime) {

    }

    @Override
    public Date ExpireTime() {
        return null;
    }

    @Override
    public void ShutDownTime(int time) {

    }

    @Override
    public int ShutDownTime() {
        return 0;
    }

    @Override
    public void Start(URL url, OnEventListener callback) {

    }

    @Override
    public ArrayList<mediacontent> MediaContentList() {
        return null;
    }

    @Override
    public ArrayList<textcontent> TextContentList() {
        return null;
    }
}
public class DownloadPlayListFactory {
    public static IPlaylistDownload downloadPlaylist(String url) {
        String ext=null;
        if (url.contains("smil")){
            Log.d(TAG, "smil playlist");
            ext="smil";
        }
        else
        {
            Log.d(TAG, "not smil playlist");
        }

        switch (ext) {
            case "smil":
                return new RemoteDownloadSMILPlaylist(url);
            case "json":
                return new RemoteDownloadJSONPlaylist();
            default:
                throw new IllegalArgumentException("Unsupported playlist type");
        }
    }
}