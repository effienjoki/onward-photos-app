package com.onward.photos.delivery;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;

import org.junit.jupiter.api.Test;

import com.onward.photos.photo.Photo;

class CloudFrontPhotoLinksTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Test
    void signsALinkThatExpiresAfterTheLifetime() throws Exception {
        CloudFrontPhotoLinks links = new CloudFrontPhotoLinks(
                "d1abc.cloudfront.net", "K2EXAMPLE", newPrivateKeyPem(),
                Duration.ofMinutes(5), Clock.fixed(NOW, ZoneOffset.UTC));

        String url = links.linkFor(photo("photos/3f2a.jpg"));

        assertThat(url).startsWith("https://d1abc.cloudfront.net/photos/3f2a.jpg?");
        assertThat(url).contains("Expires=" + NOW.plus(Duration.ofMinutes(5)).getEpochSecond());
        assertThat(url).contains("Signature=");
        assertThat(url).contains("Key-Pair-Id=K2EXAMPLE");
    }

    @Test
    void refusesToStartWithoutAKey() {
        assertThatThrownBy(() -> new CloudFrontPhotoLinks(
                "d1abc.cloudfront.net", "K2EXAMPLE", " ", Duration.ofMinutes(5), Clock.systemUTC()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("private-key");
    }

    @Test
    void refusesAKeyThatIsNotPem() {
        assertThatThrownBy(() -> CloudFrontPhotoLinks.parsePrivateKey("not a key"))
                .isInstanceOf(IllegalStateException.class);
    }

    private static String newPrivateKeyPem() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();
        String body = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(pair.getPrivate().getEncoded());
        return "-----BEGIN PRIVATE KEY-----\n" + body + "\n-----END PRIVATE KEY-----\n";
    }

    private static Photo photo(String key) {
        return new Photo(1L, key, "Parcel at door", null, "ONW-1", "Rider", "image/jpeg", 100,
                OffsetDateTime.parse("2026-12-03T09:00:00Z"));
    }
}
