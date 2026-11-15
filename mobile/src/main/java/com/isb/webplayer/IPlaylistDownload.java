package com.isb.webplayer;

import java.net.URL;
import java.util.ArrayList;
import java.util.Date;

public interface IPlaylistDownload{

    void init(String dir);
    void ExpireTime(Date expiretime);
    Date ExpireTime();
    void ShutDownTime(int time);
    int ShutDownTime();
    void Start(URL url, OnEventListener callback);
    ArrayList<mediacontent> MediaContentList();
    ArrayList<textcontent> TextContentList();

}
