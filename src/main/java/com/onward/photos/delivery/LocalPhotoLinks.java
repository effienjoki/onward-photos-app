package com.onward.photos.delivery;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.onward.photos.photo.Photo;

/** Local development only: photos are served by the app from disk. */
@Component
@Profile("local")
public class LocalPhotoLinks implements PhotoLinks {

    @Override
    public String linkFor(Photo photo) {
        return "/photos/" + photo.id() + "/image";
    }
}
