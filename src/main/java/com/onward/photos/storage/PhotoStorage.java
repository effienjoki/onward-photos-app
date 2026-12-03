package com.onward.photos.storage;

import java.io.InputStream;

/** Saves photo files. Viewing is done through {@link com.onward.photos.delivery.PhotoLinks}. */
public interface PhotoStorage {

    void save(String key, InputStream content, long size, String contentType);
}
