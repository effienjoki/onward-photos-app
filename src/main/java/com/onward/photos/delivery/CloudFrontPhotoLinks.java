package com.onward.photos.delivery;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.onward.photos.photo.Photo;

import software.amazon.awssdk.services.cloudfront.CloudFrontUtilities;
import software.amazon.awssdk.services.cloudfront.model.CannedSignerRequest;

/**
 * Signs CloudFront links so a photo can only be viewed for a short time.
 * The private key comes from Secrets Manager through the ECS task definition;
 * it is never in the code or the image.
 */
@Component
@Profile("!local")
public class CloudFrontPhotoLinks implements PhotoLinks {

    private final CloudFrontUtilities cloudFront = CloudFrontUtilities.create();
    private final String domain;
    private final String keyPairId;
    private final PrivateKey privateKey;
    private final Duration lifetime;
    private final Clock clock;

    @Autowired
    public CloudFrontPhotoLinks(@Value("${onward.cdn.domain}") String domain,
                                @Value("${onward.cdn.key-pair-id}") String keyPairId,
                                @Value("${onward.cdn.private-key}") String privateKeyPem,
                                @Value("${onward.cdn.link-lifetime:5m}") Duration lifetime) {
        this(domain, keyPairId, privateKeyPem, lifetime, Clock.systemUTC());
    }

    CloudFrontPhotoLinks(String domain, String keyPairId, String privateKeyPem, Duration lifetime, Clock clock) {
        this.domain = requireValue(domain, "onward.cdn.domain");
        this.keyPairId = requireValue(keyPairId, "onward.cdn.key-pair-id");
        this.privateKey = parsePrivateKey(requireValue(privateKeyPem, "onward.cdn.private-key"));
        this.lifetime = lifetime;
        this.clock = clock;
    }

    @Override
    public String linkFor(Photo photo) {
        CannedSignerRequest request = CannedSignerRequest.builder()
                .resourceUrl("https://" + domain + "/" + photo.photoKey())
                .privateKey(privateKey)
                .keyPairId(keyPairId)
                .expirationDate(clock.instant().plus(lifetime))
                .build();
        return cloudFront.getSignedUrlWithCannedPolicy(request).url();
    }

    /** Reads a PKCS#8 PEM private key ("-----BEGIN PRIVATE KEY-----"). */
    static PrivateKey parsePrivateKey(String pem) {
        String base64 = pem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        try {
            byte[] der = Base64.getDecoder().decode(base64);
            return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
        } catch (IllegalArgumentException | GeneralSecurityException e) {
            throw new IllegalStateException("The CloudFront private key is not a valid PKCS#8 RSA key", e);
        }
    }

    private static String requireValue(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(name + " is not set");
        }
        return value.trim();
    }
}
