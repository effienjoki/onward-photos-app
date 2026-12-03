package com.onward.photos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.Test;

/** Guards the libraries the AWS JDBC wrapper needs at runtime in AWS. */
class DatabaseDriverTest {

    @Test
    void wrapperDriverAcceptsTheAppsDatabaseUrl() throws Exception {
        assertThat(new software.amazon.jdbc.Driver()
                .acceptsURL("jdbc:aws-wrapper:postgresql://db.example:5432/photos?sslmode=require"))
                .isTrue();
    }

    @Test
    void secretsManagerPluginAndItsJsonLibraryArePresent() {
        assertThatCode(() -> {
            Class.forName("software.amazon.jdbc.plugin.AwsSecretsManagerConnectionPluginFactory");
            Class.forName("com.fasterxml.jackson.databind.ObjectMapper");
            Class.forName("software.amazon.awssdk.services.secretsmanager.SecretsManagerClient");
            Class.forName("org.postgresql.Driver");
        }).doesNotThrowAnyException();
    }
}
