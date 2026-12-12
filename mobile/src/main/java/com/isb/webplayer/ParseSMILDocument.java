package com.isb.webplayer;

import android.graphics.Color;


import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.Date;

public class ParseSMILDocument extends Playlist  implements IParse<Document> {

    OnEventListener<Integer> callback;
    int Debug =0;

    String title;
    Document doc;
  //  AppContext context;
    int textBackgroundColor = 0;
    int textColor = 0;
    float backgroundOpacity = 0.0f;
    String nodename = "no name";
    Element rootnode;
    NodeList seqnodes;
    NodeList media;
    NodeList metanodes;
    NodeList regionnodes;
    Node src;
    Node dur;
    Node mod;
    Node type;



    public ParseSMILDocument(AppContext context) {

    }

    @Override
    public void Parse(Document urlInput, OnEventListener<Integer> callback) {
        doc = urlInput;
        this.callback = callback;
        Date now;
        rootnode = doc.getDocumentElement();
        NamedNodeMap attrs = rootnode.getAttributes();
        if (attrs.getLength() == 0) {
            //   if (Debug > 0) tvmsg.setText("Failed to root node attributes");
            Exception ex = new Exception("Document has no Length");
            this.callback.onFailure(ex);
            return;
        }
        Node debug = attrs.getNamedItem("Debug");

        if (debug != null) Debug = Integer.parseInt(debug.getNodeValue());

        //   if (context.Debug == 0) context.tvmsg.setVisibility(View.GONE);
        Node Title = attrs.getNamedItem("title");
        title = Title.getNodeValue();

        metanodes = doc.getElementsByTagName("meta");


        mediacontents.clear();
        textcontents.clear();

        for(int index=0; index< metanodes.getLength(); index++)
        {
            attrs=metanodes.item(index).getAttributes();
            Node name=attrs.getNamedItem("name");
            Node content=attrs.getNamedItem("content");
            OleAutomationDateUtil jj= new OleAutomationDateUtil();

            if(name.getNodeValue().toLowerCase().contains("expires"))
            {
                ExpireTime(jj.fromOADate(Double.parseDouble(content.getNodeValue())));

            }
            else if(name.getNodeValue().toLowerCase().contains("now"))
            {
                now=jj.fromOADate(Double.parseDouble(content.getNodeValue()));

            }
            else if(name.getNodeValue().toLowerCase().contains("shutdown"))
            {
                ShutDownTime(Integer.parseInt(content.getNodeValue()));

            }
        }


        regionnodes = doc.getElementsByTagName("region");

        for (int index = 0; index < regionnodes.getLength(); index++) {
            attrs = regionnodes.item(index).getAttributes();
            Node ntextColor = attrs.getNamedItem("textColor");
            attrs.getNamedItem("textFontSize");
            Node textBackGroundColor = attrs.getNamedItem("textBackgroundColor");
            textBackgroundColor = Color.parseColor(textBackGroundColor.getNodeValue());
            textColor = Color.parseColor(ntextColor.getNodeValue());
            //  context.tvMarq.setTextColor(textColor);
            textColor = Color.parseColor(ntextColor.getNodeValue());

            int bk = Color.parseColor(textBackGroundColor.getNodeValue());

            Node nbackgroundOpacity = attrs.getNamedItem("backgroundOpacity");
            backgroundOpacity = Float.parseFloat(nbackgroundOpacity.getNodeValue().replace("%", ""));
            backgroundOpacity = backgroundOpacity / 100;
            //   context.tvMarq.setBackgroundColor(context.adjustAlpha(bk, backgroundOpacity));

        }


        seqnodes = doc.getElementsByTagName("seq");
        media = seqnodes.item(0).getChildNodes();

        for (int index = 0; index < media.getLength(); index++) {
            attrs = media.item(index).getAttributes();

            nodename = media.item(index).getNodeName();

            src = attrs.getNamedItem("src");
            dur = attrs.getNamedItem("dur");
            mod = attrs.getNamedItem("modified");
            type = attrs.getNamedItem("type");

            if (nodename.toLowerCase().contains("animation")) {
                if (dur != null)
                    mediacontents.add(new mediacontent(src.getNodeValue(), dur.getNodeValue(), media_type.swf));
                else
                    mediacontents.add(new mediacontent(src.getNodeValue(), media_type.swf));
            } else if (nodename.toLowerCase().contains("video")) {

                if (dur != null && mod != null)
                    mediacontents.add(new mediacontent(src.getNodeValue(), dur.getNodeValue(), mod.getNodeValue(), media_type.video));
                else
                    mediacontents.add(new mediacontent(src.getNodeValue(), media_type.video));
            } else if (nodename.toLowerCase().contains("img")) {

                if (dur != null && mod != null)
                    mediacontents.add(new mediacontent(src.getNodeValue(), dur.getNodeValue(), mod.getNodeValue(), media_type.image));
                else
                    mediacontents.add(new mediacontent(src.getNodeValue(), media_type.html));

            } else if (nodename.toLowerCase().contains("ref") && type != null) {

                if (type.getNodeValue().contains("html")) {
                    if (dur != null)
                        mediacontents.add(new mediacontent(src.getNodeValue(), dur.getNodeValue(), media_type.html));
                    else
                        mediacontents.add(new mediacontent(src.getNodeValue(), media_type.html));
                } else if (type.getNodeValue().contains("widget")) {
                    if (dur != null)
                        mediacontents.add(new mediacontent(src.getNodeValue(), dur.getNodeValue(), media_type.widget));
                    else
                        mediacontents.add(new mediacontent(src.getNodeValue(), media_type.widget));
                }

            } else {

                mediacontents.add(new mediacontent(src.getNodeValue(), media_type.none));
            }


        }

        media = seqnodes.item(1).getChildNodes();
        //	tv.setText("got seq 2 number="+ media.getLength());
        for (int index = 0; index < media.getLength(); index++) {
            attrs = media.item(index).getAttributes();

            nodename = media.item(index).getNodeName();
            dur = attrs.getNamedItem("dur");
            if (nodename.toLowerCase().contains("smiltext")) {

                String desc = media.item(index).getTextContent();
                if (dur != null)
                    textcontents.add(new textcontent(desc, dur.getNodeValue()));
                else textcontents.add(new textcontent(desc));
            }
        }
        this.callback.onSuccess(1);
    }



}
