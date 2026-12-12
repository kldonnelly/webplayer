package com.isb.webplayer;
import static android.content.ContentValues.TAG;

import android.util.Log;

import org.w3c.dom.Document;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;



class RemoteDownloadJSONPlaylist implements IConnectPlaylist{


    @Override
    public boolean IsSupported(String url) {
        return url.contains("json");
    }

    @Override
    public void Connect(String stream, OnEventListener<Integer> callback) {

    }

    @Override
    public int textColor() {
        return 0;
    }

    @Override
    public int textBackGroundColor() {
        return 0;
    }

    @Override
    public float backgroundOpacity() {
        return 0;
    }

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
    public ArrayList<mediacontent> MediaContentList() {
        return null;
    }

    @Override
    public ArrayList<textcontent> TextContentList() {
        return null;
    }

    @Override
    public void SaveDocument(String path) {

    }
}
public class DownloadPlayListFactory {

   static ArrayList<IConnectPlaylist>  playlists = new ArrayList<>();

    public static void init(){
        playlists.add(new SMILOpenRemote());
        playlists.add(new RemoteDownloadJSONPlaylist());
    }


    public static IConnectPlaylist downloadPlaylist(String url) {


        for (IConnectPlaylist playlist : playlists) {
          if (playlist.IsSupported(url)){
              Log.d(TAG, "url is supported");
              return playlist;
          }
        }

        throw new IllegalArgumentException("Unsupported playlist type");
    }
}