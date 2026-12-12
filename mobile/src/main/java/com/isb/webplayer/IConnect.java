package com.isb.webplayer;

public interface IConnect<T,U> {

    boolean IsSupported(U url);
    void Connect(T stream, OnEventListener<Integer> callback);

}
