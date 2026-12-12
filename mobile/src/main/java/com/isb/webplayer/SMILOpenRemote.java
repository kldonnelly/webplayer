package com.isb.webplayer;

import android.os.AsyncTask;
import android.util.Log;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import android.graphics.Color;
import android.widget.TextView;

public class SMILOpenRemote extends AsyncTask<String, Integer, Integer> implements IConnectPlaylist {

    Document doc = null;
    private ParseSMILDocument parser = null;
    String error;
    private OnEventListener<Integer> mCallBack;
    public Exception mException;

    public SMILOpenRemote() {
        parser = new ParseSMILDocument(null);
        Calendar rightNow = Calendar.getInstance();


        rightNow.add(Calendar.HOUR, 1);

        parser.ExpireTime(rightNow.getTime());


    }

    @Override
    protected Integer doInBackground(String... urls) {
        // TODO Auto-generated method stub
        Log.d("ContentValues", "do in background");

        doc = getDocParser(urls[0]);
        if (doc != null) return 1;
        if (mException == null) mException = new Exception("Unknown error");
        mCallBack.onFailure(mException);
        return -6;
    }

    /**
     *
     */
    private Document getDocParser(String url) {

        Document doc = null;

        try {
            URL playlist = new URL(url);
            Log.d("ContentValues", String.valueOf(playlist));
            HttpURLConnection connection = (HttpURLConnection)playlist.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            int status = connection.getResponseCode();

            Log.d("ContentValues","status=" + String.valueOf(status));
            InputStream urlInputStream = connection.getInputStream();

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            doc = dBuilder.parse(urlInputStream);
            doc.getDocumentElement().normalize();



        } catch (ParserConfigurationException | IOException | SAXException e) {
            mException = e;
            error = e.getMessage();

        }


        return doc;
    }




    @Override
    protected void onPostExecute(Integer result) {
        Log.d("ContentValues", "onPostExecute");
        if (doc == null || result < 0) {

            //	tvmsg.setText("Failed to get document result="+ result.toString());
            return;
        }


        parser.Parse(doc, new OnEventListener<Integer>() {
            @Override
            public void onSuccess(Integer result) {

                Log.d("ContentValues", "ParseSMILDocument onSuccess");

                if (parser.MediaContentList().size() > 1) {

                    mCallBack.onSuccess(result);


                } else {
                    if (mException == null) mException = new Exception("no media content");
                    mCallBack.onFailure(mException);

                }


            }

            @Override
            public void onFailure(Exception e) {

            }
        });


    }


    public  void SaveDocument(String contentonmediadrive) {

        try {


            TransformerFactory transformerfactory =
                    TransformerFactory.newInstance();
            Transformer transformer =
                    transformerfactory.newTransformer();


            DOMSource source = new DOMSource(doc);
            String localfile =contentonmediadrive+ File.separator +"playlist.xml";
            Log.d("ContentValues", localfile);
            File file = new File(localfile);
            FileOutputStream _stream = new FileOutputStream(file);
            // FileOutputStream _stream=openFileOutput(contentonmediadrive+File.separator+"playlist.xml", MODE_WORLD_WRITEABLE);
            StreamResult result = new StreamResult(_stream);
            transformer.transform(source, result);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    @Override
    public boolean IsSupported(String url) {
        return url.contains("smil");
    }

    @Override
    public void Connect(String url, OnEventListener<Integer> callback) {
        mCallBack = callback;
        Log.d("ContentValues", "Connect");
        try {

            Log.d("ContentValues", "execute");
            this.execute(url);
        } catch (Exception e) {
            Log.d("ContentValues",e.getMessage());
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
        parser.ExpireTime(expiretime);
    }

    @Override
    public Date ExpireTime() {
        return parser.ExpireTime();
    }

    @Override
    public void ShutDownTime(int time) {

        parser.ShutDownTime(time);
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


}
