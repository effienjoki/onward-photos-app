package com.onward.photos.storage;

import java.io.InputStream;

public interface PhotoStorage {

    void save(String key, InputStream content, long size, String contentType);

    InputStream load(String key);
}