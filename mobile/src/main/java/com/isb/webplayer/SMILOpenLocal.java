package com.isb.webplayer;

import android.graphics.Color;
import android.view.View;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

public class SMILOpenLocal implements IConnectPlaylist {

    private OnEventListener<Integer> mCallBack;

   private ParseSMILDocument parser = null;


    public SMILOpenLocal(AppContext context) {
        //  this.context=context;
        parser = new ParseSMILDocument(null);
    }


    @Override
    public boolean IsSupported(String url) {
        return url.contains("File");
    }

    @Override
    public void Connect(String url, OnEventListener<Integer> callback) {
        mCallBack = callback;

        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder;
        File file = new File(url);



        try {
            FileInputStream _stream = new FileInputStream(file);
            dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(_stream);


            parser.Parse(doc, new OnEventListener<Integer>() {


                @Override
                public void onSuccess(Integer result) {
                    mCallBack.onSuccess(1);
                }

                @Override
                public void onFailure(Exception e) {

                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public int textColor() {
        return parser.textColor;
    }

    @Override
    public int textBackGroundColor() {
        return parser.textBackgroundColor;
    }

    @Override
    public float backgroundOpacity() {
        return parser.backgroundOpacity;
    }

    @Override
    public void init(String dir) {

    }

    @Override
    public void ExpireTime(Date expiretime) {

    }

    @Override
    public Date ExpireTime() {
        return parser.ExpireTime();
    }

    @Override
    public void ShutDownTime(int time) {

    }

    @Override
    public int ShutDownTime() {
        return parser.ShutDownTime();
    }

    @Override
    public ArrayList<mediacontent> MediaContentList() {
        return parser.MediaContentList();
    }

    @Override
    public ArrayList<textcontent> TextContentList() {
        return parser.TextContentList();
    }

    @Override
    public void SaveDocument(String path) {

    }
}
