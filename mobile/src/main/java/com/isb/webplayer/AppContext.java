package com.isb.webplayer;

import android.content.BroadcastReceiver;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.util.Log;
import android.view.MotionEvent;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.isb.webplayer.ui.login.LoginFragment;
import com.sprylab.android.widget.TextureVideoView;

import org.w3c.dom.Document;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public class AppContext {


    public AppContext(){



    }

    PackageInfo pi=null;
    int Debug = 0;
    WebCam uwc;
    AtomicInteger cameras = new AtomicInteger(-2);
    Identifiers ids = new Identifiers();

    public CameraPreview mPreview;
    public int PictureIndex = 1;

    public TextView tvmsg;


    DownloadTask dwnltsk = null;
     Paint mPaint;
    float mTextWidth;
    TextView tvMarq;
     BroadcastReceiver hdmiMonitor = null;


    int smiltextcontenindex = -1;
    Duration durThread;

    TextureVideoView mVideoView;
    WebView mWebView;
    WebView mwebViewInteractive;
    ImageView mImageView;
    DisplayArray m_disparray;
    String contentonmediadrive;

    IPlaylist playlist;

    int ShutDownTime =0;

    String error;
    int videoplayfailcount = 0;
    int remotecontenindex = -1;

    String versionName;
    long r;

    //  private String android_id;
     String AdID;
    //  private String latitude,longitude;
     FusedLocationProviderClient mFusedLocationClient;
    spotify m_spotify;

    String baseurl;
    String DomainName;
    String title;
    String password;
    int menu_interactive_index = 0;
     ArrayList<IInteractiveMenuInjection> PageFinished = new ArrayList<>();
    //  private ArrayList<IInteractiveMenuInjection> PageStarted = new ArrayList<>();
    IInteractiveMenuInjection imenulocal = new InteractiveMenuLocal();



    MotionEvent me=null;

    public final int interval = 30000; // 30 Second
    String interactiveurl = null;
    //public Handler handler_interactive = new Handler();

}
