package com.isb.webplayer;

import android.accounts.Account;
import android.accounts.AccountManager;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;

import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Paint;
import android.hardware.Camera;
import android.location.Location;

import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;

import androidx.preference.Preference;
import androidx.appcompat.widget.Toolbar;

import android.util.DisplayMetrics;
import android.view.View;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.app.Activity;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.TranslateAnimation;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import android.widget.FrameLayout;

import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.graphics.Color;


import java.io.File;


import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.NetworkInterface;
import java.net.URL;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;


import android.util.Log;


import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.isb.webplayer.ui.login.LoginFragment;



import android.widget.Toast;

import androidx.preference.PreferenceManager;

import androidx.core.content.ContextCompat;

import com.google.android.gms.location.LocationServices;

import com.google.common.net.InternetDomainName;

import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceFragmentCompat;
import androidx.webkit.WebViewCompat;


public class MainActivity extends AppCompatActivity {


    private static LoginFragment lf = null;

    private static MainActivity.SettingsFragment sf = null;
    private final Handler handler_interactive = new Handler();
    AppContext appcontext = new AppContext();
    SMILOpenLocal lol = new SMILOpenLocal(appcontext);


    private final Runnable runnable = () -> {

        if (appcontext.mwebViewInteractive != null)
            appcontext.mwebViewInteractive.loadUrl(appcontext.interactiveurl);

    };

    private void runlocaldoc() {


        try {



            lol.Connect(appcontext.contentonmediadrive + File.pathSeparator + "playlist.xml", new OnEventListener<Integer>() {


                @Override
                public void onSuccess(Integer result) {

                    if (lol.MediaContentList().size() > 1) {

                        appcontext.playlist = lol;

                        playnextOnUiThread();
                    }


                    if (!appcontext.playlist.TextContentList().isEmpty()) {
                        appcontext.smiltextcontenindex = -1;
                     //   appcontext.textcontents = lol.TextContentList();
                        textcontent stx = appcontext.playlist.TextContentList().get(++appcontext.smiltextcontenindex);
                        appcontext.tvMarq.setVisibility(View.VISIBLE);
                        appcontext.tvMarq.setText(stx.description);
                        appcontext.tvMarq.setTextColor( appcontext.playlist.textColor());
                        appcontext.tvMarq.setBackgroundColor(appcontext.playlist.textBackGroundColor());
                        crawltext(stx.dur);
                    }
                }

                @Override
                public void onFailure(Exception e) {

                }
            });


        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }


    private static class SSLTolerentWebViewClient extends WebViewClient {

        private Activity activity = null;

        public SSLTolerentWebViewClient(Activity activity) {
            this.activity = activity;
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView webView, WebResourceRequest request) {
            String url = request.getUrl().getPath();
            Log.d("Activity", "shouldOverrideUrlLoading url=" + url);
            assert url != null;

            //   Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            //    activity.startActivity(intent);
            return false;
        }

        @Override

        public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
            handler.proceed(); // Ignore SSL certificate errors
        }
    }


    protected boolean shouldAskPermissions() {
        return true;
    }

    protected void askPermissions() {
        String[] permissions = {
                "android.permission.READ_EXTERNAL_STORAGE",
                "android.permission.WRITE_EXTERNAL_STORAGE"
        };
        int requestCode = 200;
        requestPermissions(permissions, requestCode);
    }


    @Override
    protected void onStart() {

        Intent hdmiStatus = registerReceiver(appcontext.hdmiMonitor, new IntentFilter("android.intent.action.HDMI_PLUGGED"));
        assert hdmiStatus != null;
        appcontext.ids.bHdmiSwitchSet = hdmiStatus.getBooleanExtra("state", false);
        Log.d("Activity", "Starting HdmiSwitchSet=" + appcontext.ids.bHdmiSwitchSet);
        super.onStart();


        if (getLastLocation() < 1) {
            appcontext.r = RemoteRefreshSmil();
            Log.d("Activity", "RemoteRefreshSmil r=" + appcontext.r + " No Location");
        }


        try {
            if (appcontext.m_spotify != null) appcontext.m_spotify.start(this);
        } catch (Exception e) {
            Log.d("Activity", "Spotify " + e.getMessage());
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Aaand we will finish off here.
        Log.d("Activity", "Stopping");
        if (appcontext.m_spotify != null) appcontext.m_spotify.Stop();
    }

    public static String getMacAddr() {
        try {
            List<NetworkInterface> all = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface nif : all) {
                if (!nif.getName().equalsIgnoreCase("wlan0")) continue;

                byte[] macBytes = nif.getHardwareAddress();
                if (macBytes == null) {
                    return "";
                }

                StringBuilder res1 = new StringBuilder();
                for (byte b : macBytes) {
                    // res1.append(Integer.toHexString(b & 0xFF) + ":");
                    res1.append(String.format("%02X-", b));
                }

                if (res1.length() > 0) {
                    res1.deleteCharAt(res1.length() - 1);
                }
                return res1.toString();
            }
        } catch (Exception ex) {
            //handle exception
        }
        return "";
    }

    public void setHideyBar() {

        // The UI options currently enabled are represented by a bitfield.
        // getSystemUiVisibility() gives us that bitfield.
        int uiOptions = getWindow().getDecorView().getSystemUiVisibility();
        int newUiOptions = uiOptions;


        // Navigation bar hiding:  Backwards compatible to ICS.

        newUiOptions |= View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;

        // Status bar hiding: Backwards compatible to Jellybean

        newUiOptions |= View.SYSTEM_UI_FLAG_FULLSCREEN;


        // Immersive mode: Backward compatible to KitKat.
        // Note that this flag doesn't do anything by itself, it only augments the behavior
        // of HIDE_NAVIGATION and FLAG_FULLSCREEN.  For the purposes of this sample
        // all three flags are being toggled together.
        // Note that there are two immersive mode UI flags, one of which is referred to as "sticky".
        // Sticky immersive mode differs in that it makes the navigation and status bars
        // semi-transparent, and the UI flag does not get cleared when the user interacts with
        // the screen.

        newUiOptions ^= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;


        getWindow().getDecorView().setSystemUiVisibility(newUiOptions);


    }

    public static float convertPixelsToDp(float px, Context context) {
        return px / ((float) context.getResources().getDisplayMetrics().densityDpi / DisplayMetrics.DENSITY_DEFAULT);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //  setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        DownloadPlayListFactory.init();

        appcontext.pi = WebViewCompat.getCurrentWebViewPackage(this);

        if (appcontext.pi != null)
            Log.d("WV", appcontext.pi.packageName + " " + appcontext.pi.versionName);

        File contentonmediadrivetemp = new File(getFilesDir() + File.separator + "media");
        contentonmediadrivetemp.mkdirs();
        appcontext.contentonmediadrive = contentonmediadrivetemp.toString();

        Log.d("Activity", "Drive: " + appcontext.contentonmediadrive);
        appcontext.dwnltsk = new DownloadTask(appcontext.contentonmediadrive);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(true);
        appcontext.tvmsg = this.findViewById(R.id.textViewdebug);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }


        getSupportActionBar().hide();

        if (shouldAskPermissions()) {
            askPermissions();
        }

        try {
            appcontext.versionName = this.getPackageManager().getPackageInfo(this.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        appcontext.mwebViewInteractive = this.findViewById(R.id.webviewinteractive);

        appcontext.mwebViewInteractive.setOnTouchListener(new View.OnTouchListener() {

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                appcontext.me = event;
                handler_interactive.removeCallbacksAndMessages(null);
                handler_interactive.postAtTime(runnable, System.currentTimeMillis() + appcontext.interval);
                handler_interactive.postDelayed(runnable, appcontext.interval);
                Log.d("Activity", "interactive clicked");
                return false;
            }
        });

        setHideyBar();

        appcontext.ids.playlist = "none";

        PreferenceManager.setDefaultValues(this, R.xml.preferences, false);

        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);
        appcontext.ids.playlist = sharedPref.getString("playlist", "none");

        appcontext.ids.email = "ctvtestdrive@gmail.com";
        String email2 = sharedPref.getString("email", appcontext.ids.email);

        appcontext.interactiveurl = sharedPref.getString("interactiveurl", null);
        //460dp height 1920 × 1080 1.777 activity_main.xml

        float h = convertPixelsToDp((float) 607.5, this);

        Log.d("Activity", "607.5 pixels = " + h + "dp");
        ViewGroup screen = findViewById(R.id.screen);
        final ProgressBar simpleProgressBar = (ProgressBar) this.findViewById(R.id.progressBar);

        if (appcontext.interactiveurl != null && !appcontext.interactiveurl.isEmpty()) {


            IInteractiveMenuInjection imenuremote = new InteractiveMenuRemote(appcontext.interactiveurl + "/inject.js");
            //   Log.d("Activity", "inject remote="+imenuremote.getjavascript());
            appcontext.PageFinished.add(appcontext.imenulocal);
            appcontext.PageFinished.add(imenuremote);

            //   imenuremote = new InteractiveMenuRemote(interactiveurl + "/pagestarded.js");
            //   Log.d("Activity", "inject remote="+imenuremote.getjavascript());
            //PageStarted.add(imenulocal);
            // PageStarted.add(imenuremote);


            screen.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 607));

            appcontext.mwebViewInteractive.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onProgressChanged(WebView view, int newProgress) {
                    super.onProgressChanged(view, newProgress);
                    Log.d("Activity", "Progress = " + newProgress);
                    if (simpleProgressBar != null) {
                        simpleProgressBar.setProgress(newProgress);
                        if (newProgress < 20) simpleProgressBar.setVisibility(View.VISIBLE);
                        else if (newProgress > 90) simpleProgressBar.setVisibility(View.GONE);
                    }

                }
            });

            appcontext.mwebViewInteractive.setWebViewClient(new SSLTolerentWebViewClient(this) {
                @Override
                public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                    // Handle the error
                    simpleProgressBar.setVisibility(View.VISIBLE);
                    Log.d("Activity", "Error Url description = " + description);

                }


                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {

                    Log.d("Activity", "url=" + url);
                    if (simpleProgressBar != null) simpleProgressBar.setVisibility(View.VISIBLE);
                    /*
                    if(me!=null && url.length() > 5 && interactiveurl.length() > 5 && url.contains(interactiveurl) != true){

                        String loading = PageStarted.get(0).getjavascript(0, 0, "loading...");
                        String temp = PageStarted.get(1).getjavascript(0, 0, "loading...");

                        if (temp != null && temp.contains("loading")) loading = temp;
                        Log.d("Activity", "inject=" + loading);
                        view.loadUrl("javascript:(function() {" + loading + "})()");

                    }

                     */
                    super.onPageStarted(view, url, favicon);
                }


                @Override
                public void onPageFinished(WebView view, String url) {
                    if (url.length() > 5 && appcontext.interactiveurl.length() > 5 && !url.contains(appcontext.interactiveurl)) {
                        Log.d("Activity", "interactive Url=" + url);
                        Log.d("Activity", "Home Url=" + appcontext.interactiveurl);
                        String inject = appcontext.PageFinished.get(0).getjavascript();
                        String temp = appcontext.PageFinished.get(1).getjavascript();

                        if (temp != null) inject = temp;
                        Log.d("Activity", "inject=" + inject);

                        view.loadUrl("javascript:(function() {" + inject + "})()");
                        appcontext.m_disparray.MuteDisplay();
                        handler_interactive.removeCallbacksAndMessages(null);
                        handler_interactive.postAtTime(runnable, System.currentTimeMillis() + appcontext.interval);
                        handler_interactive.postDelayed(runnable, appcontext.interval);
                    } else appcontext.m_disparray.UnMuteDisplay();

                    if (simpleProgressBar != null) simpleProgressBar.setVisibility(View.GONE);
                    super.onPageFinished(view, url);
                }

                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {

                    Log.d("Activity", "requesturl=" + request.getUrl());
                    return false;
                }


            });


            appcontext.mwebViewInteractive.getSettings().setJavaScriptEnabled(true);
            WebSettings settings = appcontext.mwebViewInteractive.getSettings();
            settings.setDomStorageEnabled(true);

            appcontext.mwebViewInteractive.loadUrl(appcontext.interactiveurl);
            appcontext.mwebViewInteractive.setVisibility(View.VISIBLE);

        } else {
            appcontext.mwebViewInteractive.setVisibility(View.GONE);


            screen.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

        }


        if (email2.contains("@")) appcontext.ids.email = email2.trim();
        else {
            Account[] accounts = AccountManager.get(this).getAccounts();
            if (accounts.length > 0) appcontext.ids.email = accounts[0].name.trim();
        }

        appcontext.baseurl = sharedPref.getString("baseurl", null);
        try {
            appcontext.DomainName = InternetDomainName.from(new URL(appcontext.baseurl).getHost()).topPrivateDomain().toString();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }

        appcontext.password = sharedPref.getString("password", "i$b$ignage");
        boolean debug = sharedPref.getBoolean("debug", false);

        if (debug) appcontext.Debug = 3;

        appcontext.mVideoView = this.findViewById(R.id.videoView1);

        appcontext.m_disparray = new DisplayArray();

        DisplayVideoView dvv = new DisplayVideoView(appcontext.mVideoView, appcontext.contentonmediadrive, new OnEventListener<Integer>() {

            @Override
            public void onSuccess(Integer result) {

                if (result == result_code.play_next.getValue()) {
                    playnextOnUiThread();
                    if (appcontext.videoplayfailcount-- < 0 && appcontext.Debug == 0)
                        appcontext.tvmsg.setVisibility(View.GONE);
                } else if (result == result_code.play_next_later.getValue()) {
                    Duration(10000);
                    if (appcontext.videoplayfailcount++ > 0) {
                        appcontext.tvmsg.setVisibility(View.VISIBLE);

                    }
                }
                Log.d("Activity", "Video play success = " + result);
            }

            @Override
            public void onFailure(Exception e) {
                //  settext(e.getMessage());
                // tvmsg.setVisibility(View.VISIBLE);
                Log.d("Activity", "Video play failed=" + e.getMessage());
                Duration(10000);
            }
        });

        appcontext.m_disparray.Add(dvv);

        appcontext.ids.android_id = Settings.Secure.getString(getApplicationContext().getContentResolver(), Settings.Secure.ANDROID_ID);
        appcontext.ids.mac_address = getMacAddr();
        Log.d("Activity", "ANDROID_ID=" + appcontext.ids.android_id);
        Log.d("Activity", "mac_address=" + appcontext.ids.mac_address);
        appcontext.uwc = new WebCam(this, appcontext.cameras);

        if (appcontext.Debug < 1) appcontext.tvmsg.setVisibility(View.GONE);
        settext(appcontext.cameras.toString() + " cameras");


        String uploadUrl = sharedPref.getString("uploadUrl", null);

        Log.d("Activity", "Upload Url=" + uploadUrl);

        if (appcontext.cameras.get() > 0) appcontext.uwc.Initialize(uploadUrl, appcontext.ids);


        appcontext.mWebView = this.findViewById(R.id.webView1);
        File dir = this.getCacheDir();
        //  mWebView.getSettings().setAppCachePath(dir.getAbsolutePath());

        DisplayWebView dwv = new DisplayWebView(getApplicationContext(), appcontext.mWebView, appcontext.contentonmediadrive, new OnEventListener<Integer>() {

            @Override
            public void onSuccess(Integer result) {

            }

            @Override
            public void onFailure(Exception e) {

                Duration(50000);
                Log.d("Activity", Objects.requireNonNull(e.getMessage()));

            }
        });
        appcontext.m_disparray.Add(dwv);

        appcontext.tvMarq = this.findViewById(R.id.textView1);


        appcontext.tvMarq.setTextColor(Color.WHITE);
        appcontext.tvMarq.setBackgroundColor(Color.RED);
        appcontext.tvmsg.setTextColor(Color.RED);

        appcontext.mImageView = this.findViewById(R.id.imageView1);

        DisplayImageView div = new DisplayImageView(appcontext.mImageView, appcontext.contentonmediadrive, new OnEventListener<Integer>() {

            @Override
            public void onSuccess(Integer result) {

                if (result == result_code.play_next_later.getValue()) Duration(10000);
            }

            @Override
            public void onFailure(Exception e) {

            }
        });
        appcontext.m_disparray.Add(div);

        //29 July 2020     mImageView.setVisibility(View.GONE);
/*
        AdvertisingIdClient.getAdvertisingId(this, new AdvertisingIdClient.Listener() {

            @Override
            public void onAdvertisingIdClientFinish(AdvertisingIdClient.AdInfo adInfo) {
                // Callback when process is over
                AdID = adInfo.getId();
                Log.d("Activity", "AdvertisingIdClient=" + AdID);
            }

            @Override
            public void onAdvertisingIdClientFail(Exception exception) {
                // Callback when process fails
            }
        });

*/
        appcontext.mPaint = new Paint();
        appcontext.mPaint.setAntiAlias(true);
        appcontext.mPaint.setStrokeWidth(1);
        appcontext.mPaint.setStrokeCap(Paint.Cap.ROUND);


        //   m_spotify= new spotify();


    }


    private void CheckShutdown() {

        if (appcontext.ShutDownTime < 0) return;

        Calendar rightNow = Calendar.getInstance();

        int now = rightNow.get(Calendar.HOUR_OF_DAY) * 60 + rightNow.get(Calendar.MINUTE);

        int diff = now - appcontext.ShutDownTime;

        if ((diff > 0) && (diff < 10)) {
            //  this.finishAffinity();
            CloseApp();
            //  Process.killProcess( Process.myPid());
            //  System.exit(0);

        }


    }

    private void playnextx() {
        CheckShutdown();

        if (appcontext.playlist.ExpireTime().compareTo(new Date()) < 0) {

            RemoteRefreshSmil();
            return;

        }

        if (appcontext.Debug > 0)
            settext("exp=" + appcontext.playlist.ExpireTime().toString() + "\nnow=" + new Date().toString() + "\nemail=" + appcontext.ids.email + "\nDebug=" + Integer.valueOf(appcontext.Debug).toString() + "\n" + appcontext.contentonmediadrive + "\nversion " + appcontext.versionName + "\nplaylistname=" + appcontext.ids.playlist + "\nBaseUrl=" + appcontext.baseurl + "\nrefreshsmil=" + Long.toString(appcontext.r) + "\nerror=" + appcontext.error + "\nshutdown=" + Integer.toString(appcontext.ShutDownTime) + "\nandroidid=" + appcontext.ids.android_id + "\nAddID=" + appcontext.AdID);
        //    if(Debug>2)tvmsg.setText("exp="+dwnloadprms.expires.toString()+"\nnow="+new Date().toString()+"\nemail="+email+"\nDebug="+Integer.valueOf(Debug).toString()+"\ntitle="+title+"\nandroidid="+android_id+"\nAddID="+AdID);


        if (appcontext.durThread != null) appcontext.durThread.interrupt();

        if (++appcontext.remotecontenindex > appcontext.playlist.MediaContentList().size() - 1) {
            appcontext.remotecontenindex = 0;
            if (appcontext.PictureIndex++ > appcontext.playlist.MediaContentList().size() - 1)
                appcontext.PictureIndex = 0;
        }

        try {


            mediacontent mc = appcontext.playlist.MediaContentList().get(appcontext.remotecontenindex);

            Log.d("MainActivity", mc.url + ", Dur = " + mc.dur);

            if (mc.type != media_type.video) Duration((int) mc.dur);

            appcontext.m_disparray.ShowDisplay(mc);
        } catch (Exception e) {
            //  Log.d("MainActivity", e.getMessage());
            Duration((int) 10000);
        }


        if (appcontext.remotecontenindex == appcontext.PictureIndex) {


            final Handler handler = new Handler();
            handler.postDelayed(() -> {
                // Do something after 5s = 5000ms
                appcontext.uwc.TakePictures();
            }, 2000);

        }


    /*
        if(m_spotify != null) {

            m_spotify.Resume();

            if (dwnloadprms.backgroundaudio != null && m_spotify.GetUri() != null) {

                String[] values = dwnloadprms.backgroundaudio.split(":");
                int index = values.length - 1;

                if (!values[index].equals(m_spotify.GetUri())) {

                    Log.d("MainActivity", values[index] + "," + m_spotify.GetUri());
                    m_spotify.SetURI(dwnloadprms.backgroundaudio);
                }
            }
        }

     */
    }


    public void playnextOnUiThread() {
        // UI code goes here
        runOnUiThread(this::playnextx);
    }

    public void LocalOpenDocumentUIThread() {

        runOnUiThread(this::runlocaldoc);
    }
/*
    void StartDownLoadTask(ArrayList<mediacontent> mediacontentlist) {
        Log.d("Activity", "StartDownLoadTask");

        ArrayList<String> downloadstringArray = new ArrayList<>();

        for (int index = 0; index < mediacontentlist.size(); index++) {
            File remotefile = new File(mediacontentlist.get(index).url);

            File localfile = new File(appcontext.contentonmediadrive + File.separator + remotefile.getName());

            if (mediacontentlist.get(index).type == media_type.video || mediacontentlist.get(index).type == media_type.image || mediacontentlist.get(index).type == media_type.widget) {
                boolean local_exists = localfile.exists();

                long local_lastModified = localfile.lastModified();
                long remote_lastModified = mediacontentlist.get(index).modified;


                if (local_exists && (remote_lastModified > local_lastModified)) {
                    //   settext("deleting  "+localfile.getAbsolutePath());
                    Log.d("PLAYLIST", "deleting file>>" + localfile.getAbsolutePath());

                    Filename fn = new Filename(localfile.getAbsolutePath(), File.separator, '.');

                    File dir = new File(fn.unzipfolder());

                    Log.d("PLAYLIST", "deleting folder>>" + dir.getAbsolutePath());


                    //	FileUtils.deleteQuietly(dir);
                    DownloadTask.deleteRecursive(dir);


                    local_exists = !localfile.delete();
                }


                if (!local_exists) downloadstringArray.add(mediacontentlist.get(index).url);
            }


        }


        if (!downloadstringArray.isEmpty()) {
            Log.d("Activity", "StartDownLoadTask size=" + downloadstringArray.size() + " Drive=" + appcontext.contentonmediadrive);


            appcontext.dwnltsk.Start(mediacontentlist,new OnEventListener<Integer[]>() {

                @Override
                public void onSuccess(Integer[] result) {
                    appcontext.tvmsg.setText(String.format("%d/%d %d %%", result[1], result[0], result[2]));
                }

                @Override
                public void onFailure(Exception e) {

                }
            });

        }

    }
*/
    long RemoteRefreshSmil() {

        URL playlist;
        String url;
        int r1 = 0;
        String boxid = appcontext.ids.mac_address;
        appcontext.error = "none";
        if (boxid.length() < 2) boxid = appcontext.ids.android_id;

        if (appcontext.ids.location != null) {
            url = appcontext.baseurl + "?email=" + appcontext.ids.email + "&playlistname=" + appcontext.ids.playlist.replace(" ", "%20") + "&error=" + appcontext.error.replace(" ", "%20") + "&id=" + boxid + "&hdmi=" + appcontext.ids.bHdmiSwitchSet + "&latitude=" + appcontext.ids.location.getLatitude() + "&longitude=" + appcontext.ids.location.getLongitude();

        } else {
            url = appcontext.baseurl + "?email=" + appcontext.ids.email + "&playlistname=" + appcontext.ids.playlist.replace(" ", "%20") + "&error=" + appcontext.error.replace(" ", "%20") + "&id=" + boxid + "&hdmi=" + appcontext.ids.bHdmiSwitchSet;

        }

        Log.d("RemoteRefreshSmil", "Connecting to Server url=" + url);
        try {
            IConnectPlaylist icc = DownloadPlayListFactory.downloadPlaylist(url);
            appcontext.videoplayfailcount = 0;
            appcontext.smiltextcontenindex = -1;


            icc.Connect(url, new OnEventListener<Integer>() {

                @Override
                public void onSuccess(Integer result) {

                    appcontext.playlist = icc;
                    Log.d("RemoteRefreshSmil", "succeeded result=" + result + appcontext.playlist.MediaContentList().size() + " items");

                    icc.SaveDocument(appcontext.contentonmediadrive);

                    playnextOnUiThread();
                    setHideyBar();
                    Objects.requireNonNull(getSupportActionBar()).hide();
                    appcontext.mWebView.clearCache(true);
                    /*
                    if  (appcontext.dwnltsk !=null){
                        appcontext.dwnltsk.StartDownLoadTask(appcontext.playlist.MediaContentList());
                    }
                    */

                  //  StartDownLoadTask(appcontext.playlist.MediaContentList());
                    appcontext.dwnltsk.Start(appcontext.playlist.MediaContentList(),new OnEventListener<Integer[]>() {

                        @Override
                        public void onSuccess(Integer[] result) {
                            appcontext.tvmsg.setText(String.format("%d/%d %d %%", result[1], result[0], result[2]));
                        }

                        @Override
                        public void onFailure(Exception e) {

                        }
                    });

                    if (!appcontext.playlist.TextContentList().isEmpty()) {

                        appcontext.smiltextcontenindex = -1;
                        textcontent stx = appcontext.playlist.TextContentList().get(++appcontext.smiltextcontenindex);
                        appcontext.tvMarq.setVisibility(View.VISIBLE);
                        appcontext.tvMarq.setText(stx.description);
                        appcontext.tvMarq.setTextColor(appcontext.playlist.textColor());
                        appcontext.tvMarq.setBackgroundColor(appcontext.playlist.textBackGroundColor());
                        Log.d("RemoteRefreshSmil", "crawl text on message=" + stx.description);
                        crawltext(stx.dur);
                    }
                }

                @Override
                public void onFailure(Exception e) {
                    Log.d("RemoteRefreshSmil", "failed opening local document e=" + e.getMessage());

                    LocalOpenDocumentUIThread();
                }
            });


        } catch (Exception e) {
            r1 = -1;
            e.printStackTrace();
        }


        return r1;

    }

    public void toggleHidyBar() {


        if (Objects.requireNonNull(getSupportActionBar()).isShowing()) getSupportActionBar().hide();
        else getSupportActionBar().show();
    }


    public void settext(final String text) {

        runOnUiThread(() -> {


            if (appcontext.tvmsg != null) appcontext.tvmsg.setText(text);

        });
    }

    public void Duration(final int timeout) {

        if (appcontext.durThread != null) {
            appcontext.durThread.interrupt();
            appcontext.durThread = null;
        }

        appcontext.durThread = new Duration(timeout, this::playnextOnUiThread);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {


        switch (event.getActionMasked()) {
            case (MotionEvent.ACTION_DOWN):
                if (appcontext.Debug > 0) settext("Action was DOWN");
                return true;
            case (MotionEvent.ACTION_MOVE):
                if (appcontext.Debug > 0) settext("Action was MOVE");
                toggleHidyBar();
                return true;
            case (MotionEvent.ACTION_UP):
                if (appcontext.Debug > 0) settext("Action was UP");
                //  toggleHidyBar();
                //  setHideyBar();
                return true;
            case (MotionEvent.ACTION_CANCEL):
                if (appcontext.Debug > 0) settext("Action was CANCEL");
                return true;
            case (MotionEvent.ACTION_OUTSIDE):
                if (appcontext.Debug > 0) settext("Movement occurred outside bounds " +
                        "of current screen element");
                return true;
            default:
                return super.onTouchEvent(event);
        }


    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    static Handler handler = new android.os.Handler() {
        @Override
        public void handleMessage(Message msg) {
            String filePath = msg.getData().getString("file"); // You can change this according to your requirement.

        }
    };


    /**
     * Get activity instance from desired context.
     */


    public static class SettingsFragment extends PreferenceFragmentCompat {


        public static Activity getActivity(Context context) {
            if (context == null) return null;
            if (context instanceof Activity) return (Activity) context;
            if (context instanceof ContextWrapper)
                return getActivity(((ContextWrapper) context).getBaseContext());
            return null;
        }

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {

            setPreferencesFromResource(R.xml.preferences, rootKey);


            Preference button = findPreference(getString(R.string.hide_button));
            assert button != null;
            button.setOnPreferenceClickListener(preference -> {
                //code for what you want it to do
                Activity ac = getActivity(preference.getContext());

                if (ac != null) {
                    View viewf = ac.findViewById(R.id.pref_container);
                    viewf.setVisibility(View.GONE);
                }
                if (sf != null) {
                    assert getFragmentManager() != null;
                    getFragmentManager().beginTransaction()
                            .hide(sf)
                            .commit();
                }
                if (lf != null) {
                    assert getFragmentManager() != null;
                    getFragmentManager().beginTransaction()
                            .hide(lf)
                            .commit();
                }
                return true;
            });

            Preference editpassword = findPreference("password");
            /*
            EditTextPreference pref=(EditTextPreference)editpassword;

            editpassword.setOnBindEditTextListener(
                    new EditTextPreference.OnBindEditTextListener() {
                        @Override
                        public void onBindEditText(@NonNull EditText editText) {
                            editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        }
                    });
            */
            assert editpassword != null;
            editpassword.setOnPreferenceChangeListener((preference, newValue) -> {
                if (newValue.toString().length() > 4) {
                    //

                    return true;
                } else {
                    // invalid you can show invalid message
                    Toast.makeText(requireContext().getApplicationContext(), "Password Too Short", Toast.LENGTH_SHORT).show();
                    return false;
                }


            });

        }

    }


    private void CloseApp() {
        Log.d("Activity", "Closing");
        settext("Closing");

        if (lf != null) {
            getSupportFragmentManager().beginTransaction().remove(lf).commitAllowingStateLoss();
            lf = null;
        }

        if (sf != null) {
            getSupportFragmentManager().beginTransaction().remove(sf).commitAllowingStateLoss();
            sf = null;
        }

        ViewGroup viewf = findViewById(R.id.pref_container);
        if (viewf != null) viewf.removeAllViews();


        //   if(sf!=null)getSupportFragmentManager().beginTransaction().remove(sf).commitAllowingStateLoss();

        if (appcontext.dwnltsk != null) {
            appcontext.dwnltsk.cancel(false);

            appcontext.tvmsg.setVisibility(View.VISIBLE);

            Log.d("Activity", "cancel download");

            try {

                appcontext.dwnltsk.get();
            } catch (InterruptedException | ExecutionException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

        }

        Log.d("Activity", "finishAffinity");
        try {
            this.finishAffinity();

            if (appcontext.mWebView.getParent() != null) {
                ((ViewGroup) appcontext.mWebView.getParent()).removeView(appcontext.mWebView);
            }


            appcontext.mWebView.removeAllViews();
            appcontext.mWebView.destroy();
        } catch (Exception e) {
            Log.d("Activity", Objects.requireNonNull(e.getMessage()));
        }


    }


    void StartCameraPreview() {
        StringBuilder err = new StringBuilder();
        Camera cam = appcontext.uwc.getCameraInstance(0, err);


        if (cam != null) {
            appcontext.mPreview = new CameraPreview(this, cam);

            FrameLayout preview = findViewById(R.id.pref_container);
            preview.addView(appcontext.mPreview);
            preview.setVisibility(View.VISIBLE);
            appcontext.mPreview.setVisibility(View.VISIBLE);
        }

    }


    void MenuTakePicture() {
        //   SurfaceView surfaceTexture = new SurfaceView(this);
        Log.d("Camera", "Menu TakePicture");

        appcontext.uwc.ids.SaveLocal = true;
        appcontext.uwc.TakePictures(0);

    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        View viewf;
        switch (item.getItemId()) {

            case R.id.action_close:

                CloseApp();

                return true;
            case R.id.action_debug:
                appcontext.Debug = 2;
                appcontext.tvmsg.setVisibility(View.VISIBLE);
                return true;
            case R.id.action_settings:

                viewf = this.findViewById(R.id.pref_container);
                viewf.setVisibility(View.VISIBLE);

                if (sf == null) {
                    sf = new SettingsFragment();

                    getSupportFragmentManager().beginTransaction()
                            .add(R.id.pref_container, sf)
                            .commit();
                } else {
                    getSupportFragmentManager().beginTransaction()
                            .show(sf)
                            .commit();

                }
                return true;
            case R.id.action_login:
                viewf = this.findViewById(R.id.pref_container);
                viewf.setVisibility(View.VISIBLE);
                if (lf == null) {
                    lf = new LoginFragment();

                    Bundle lfargs = new Bundle();
                    lfargs.putString("password", appcontext.password);
                    lfargs.putString("DomainName", appcontext.DomainName);
                    lfargs.putString("version", appcontext.pi.packageName + "\n" + appcontext.pi.versionName + "\n" + appcontext.baseurl + "\n" + appcontext.ids.email + "\n" + appcontext.ids.playlist);
                    lf.setArguments(lfargs);
                    getSupportFragmentManager().beginTransaction()
                            .add(R.id.pref_container, lf)
                            .commit();
                } else {

                    getSupportFragmentManager().beginTransaction()
                            .show(lf)
                            .commit();

                }
                return true;
            case R.id.action_hide:

                toggleHidyBar();
                //  setHideyBar();
                viewf = this.findViewById(R.id.pref_container);
                if (viewf != null) viewf.setVisibility(View.GONE);

                return true;
            case R.id.action_camera:
                StartCameraPreview();
                return true;

            case R.id.action_picture:
                MenuTakePicture();
                return true;

            case 10:

                return true;

            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private void crawltext(long dur) {

        DisplayMetrics dm = new DisplayMetrics();
        this.getWindowManager().getDefaultDisplay().getMetrics(dm);

        int xDest = dm.widthPixels;


        appcontext.mPaint.setTextSize(appcontext.tvMarq.getTextSize());
        appcontext.mPaint.setTypeface(appcontext.tvMarq.getTypeface());

        appcontext.mTextWidth = appcontext.mPaint.measureText(appcontext.tvMarq.getText().toString());

        TranslateAnimation anim = new TranslateAnimation(xDest, -appcontext.mTextWidth, 0, 0);
        anim.setDuration(dur);
        anim.setInterpolator(new LinearInterpolator());
        //   anim.setRepeatCount(100);
        anim.setFillAfter(true);
        appcontext.tvMarq.startAnimation(anim);

        anim.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {

                try {
                    textcontent stx = appcontext.playlist.TextContentList().get(appcontext.smiltextcontenindex++);
                    appcontext.tvMarq.setText(stx.description);
                    if (appcontext.smiltextcontenindex >= appcontext.playlist.TextContentList().size() - 1)
                        appcontext.smiltextcontenindex = 0;
                    crawltext(stx.dur);
                } catch (Exception e) {
                    Log.d("Activity", Objects.requireNonNull(e.getMessage()));
                }
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
    }

    int getLastLocation() {

        Log.d("Activity", "Build Version=" + Build.VERSION.SDK_INT);

        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            Log.d("Activity", "no location permission");


            return 0;
        }


        appcontext.mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        Task<Location> task = appcontext.mFusedLocationClient.getLastLocation();


        task.addOnCompleteListener(task1 -> {
            if (task1.isSuccessful()) {
                // Task completed successfully
                Location location = task1.getResult();
                if (location != null) {
                    // Logic to handle location object
                    appcontext.ids.location = location;
                    String msg = "Updated Location: " +
                            appcontext.ids.location.getLatitude() + "," +
                            appcontext.ids.location.getLongitude();
                    Log.d("Activity", msg);
                } else {
                    Log.d("Activity", "Location null");
                }

            } else {
                // Task failed with an exception
                Exception exception = task1.getException();
                assert exception != null;
                appcontext.ids.location.setProvider("NoApi");
                Log.d("Activity", "Location: " + Objects.requireNonNull(exception.getMessage()));
            }

            appcontext.r = RemoteRefreshSmil();
            Log.d("Activity", "RemoteRefreshSmil r=" + appcontext.r);


        });
        return 1;

    }


}
