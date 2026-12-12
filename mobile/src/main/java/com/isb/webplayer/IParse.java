package com.isb.webplayer;

public interface IParse<T> {
    void Parse(T urlInput, OnEventListener<Integer> callback);

}

