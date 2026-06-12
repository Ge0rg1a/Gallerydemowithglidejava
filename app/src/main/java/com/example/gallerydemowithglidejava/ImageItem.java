package com.example.gallerydemowithglidejava;

import android.net.Uri;

public class ImageItem {
    private Uri uri;
    private String name;

    public ImageItem(Uri uri, String name) {
        this.uri = uri;
        this.name = name;
    }

    public Uri getUri() {
        return uri;
    }

    public String getName() {
        return name;
    }
}