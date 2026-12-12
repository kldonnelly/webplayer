package com.isb.webplayer;



public interface IDownload<T,U> {


    void Start(T urlInput, OnEventListener<U> callback);



}
