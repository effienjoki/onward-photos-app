package com.onward.photos.delivery;

import com.onward.photos.photo.Photo;

/**
 * Gives the address the browser uses to load a photo.
 * In AWS this is a short-lived signed CloudFront link; locally it is an app URL.
 */
public interface PhotoLinks {

    String linkFor(Photo photo);
}
