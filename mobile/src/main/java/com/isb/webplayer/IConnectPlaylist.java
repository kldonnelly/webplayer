package com.isb.webplayer;

import org.w3c.dom.Document;

import java.io.InputStream;
import java.net.URL;

public interface IConnectPlaylist extends IPlaylist, IConnect<String,String> {

    void SaveDocument(String path);
}
