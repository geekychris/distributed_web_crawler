package com.webcrawler;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * DISTWC-2: the S3/MinIO credentials must come from the environment
 * (${S3_ACCESS_KEY} / ${S3_SECRET_KEY}) with no hardcoded literal or default.
 */
public class S3CredentialsConfigTest {

    private static String read(String name) throws Exception {
        try (InputStream in = getClass0().getResourceAsStream("/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Class<?> getClass0() {
        return S3CredentialsConfigTest.class;
    }

    private static void assertPlaceholder(String file, String key, String content, String env) {
        Matcher m = Pattern.compile("(?m)^\\s*" + Pattern.quote(key) + "\\s*[:=]\\s*(.*?)\\s*$").matcher(content);
        assertTrue(m.find(), file + " has no " + key);
        // Deliberately not assertEquals: a failure must never echo the literal value.
        assertTrue(("${" + env + "}").equals(m.group(1)),
            file + ": " + key + " must be exactly ${" + env + "} (no literal, no default)");
    }

    @Test
    void applicationYmlReadsS3KeysFromEnv() throws Exception {
        String yml = read("application.yml");
        assertPlaceholder("application.yml", "access-key-id", yml, "S3_ACCESS_KEY");
        assertPlaceholder("application.yml", "secret-access-key", yml, "S3_SECRET_KEY");
    }

    @Test
    void applicationPropertiesReadsS3KeysFromEnv() throws Exception {
        String props = read("application.properties");
        assertPlaceholder("application.properties", "s3.access-key-id", props, "S3_ACCESS_KEY");
        assertPlaceholder("application.properties", "s3.secret-access-key", props, "S3_SECRET_KEY");
    }
}
