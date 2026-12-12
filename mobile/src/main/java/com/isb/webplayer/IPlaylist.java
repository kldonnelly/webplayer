package com.isb.webplayer;

import java.util.ArrayList;
import java.util.Date;

public interface IPlaylist{

    int textColor();
    int textBackGroundColor();
    float backgroundOpacity();
    void init(String dir);
    void ExpireTime(Date expiretime);
    Date ExpireTime();
    void ShutDownTime(int time);
    int ShutDownTime();

    ArrayList<mediacontent> MediaContentList();
    ArrayList<textcontent> TextContentList();

}

class Playlist implements IPlaylist{

    int textColor;
    int textBackGroundColor;

    float backgroundOpacity;

    Date ExpireTime;

    int ShutDownTime;

    ArrayList<mediacontent> mediacontents = new ArrayList<>();
    ArrayList<textcontent> textcontents = new ArrayList<>();
    @Override
    public int textColor() {
        return textColor;
    }

    @Override
    public int textBackGroundColor() {
        return textBackGroundColor;
    }

    @Override
    public float backgroundOpacity() {
        return backgroundOpacity;
    }

    @Override
    public void init(String dir) {

    }

    @Override
    public void ExpireTime(Date expiretime) {
        ExpireTime = expiretime;
    }

    @Override
    public Date ExpireTime() {
        return ExpireTime;
    }

    @Override
    public void ShutDownTime(int time) {

    }

    @Override
    public int ShutDownTime() {
        return ShutDownTime;
    }

    @Override
    public ArrayList<mediacontent> MediaContentList() {

        return mediacontents;
    }

    @Override
    public ArrayList<textcontent> TextContentList() {
        return textcontents;
    }
}
