package com.webcrawler;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * DISTWC-1: the resolved dependency versions must be at or above the first release
 * that fixes the reported advisories. Versions are read from the Maven metadata
 * (META-INF/maven/&lt;group&gt;/&lt;artifact&gt;/pom.properties) of the jars on the classpath.
 */
public class VulnerableDependenciesTest {

    private static final String[][] MINIMUMS = {
        {"org.apache.tomcat.embed", "tomcat-embed-core", "10.1.58"},
        {"org.apache.tomcat.embed", "tomcat-embed-websocket", "10.1.19"},
        {"io.netty", "netty-handler", "4.1.137"},
        {"io.netty", "netty-codec", "4.1.136"},
        {"io.netty", "netty-codec-http", "4.1.137"},
        {"io.netty", "netty-codec-http2", "4.1.136"},
        {"io.netty", "netty-common", "4.1.118"},
        {"org.apache.kafka", "kafka-clients", "3.9.2"},
        {"com.fasterxml.jackson.core", "jackson-databind", "2.18.11"},
        {"com.fasterxml.jackson.core", "jackson-core", "2.18.11"},
        {"org.springframework", "spring-web", "6.1.21"},
        {"org.springframework", "spring-webmvc", "6.1.21"},
        {"org.springframework", "spring-context", "6.1.20"},
        {"com.nimbusds", "nimbus-jose-jwt", "9.37.4"},
        {"commons-io", "commons-io", "2.14.0"},
        {"net.minidev", "json-smart", "2.5.2"},
        {"org.jsoup", "jsoup", "1.23.2"},
        {"org.xerial.snappy", "snappy-java", "1.1.10.9"},
        {"org.lz4", "lz4-java", "1.8.1"},
        {"at.yawk.lz4", "lz4-java", "1.11.4"},
        {"com.google.guava", "guava", "33.7.2"},
        {"org.apache.commons", "commons-configuration2", "2.15.0"},
        {"io.projectreactor.netty", "reactor-netty-http", "1.2.8"},
        {"org.assertj", "assertj-core", "3.27.7"},
        {"org.apache.commons", "commons-lang3", "3.18.0"},
        {"org.apache.commons", "commons-compress", "1.26.0"},
        {"com.jayway.jsonpath", "json-path", "2.9.0"},
        {"ch.qos.logback", "logback-core", "1.5.34"},
        {"com.vaadin", "flow-server", "24.9.8"},
        {"com.vaadin", "vaadin-upload-flow", "24.7.7"},
        {"org.apache.logging.log4j", "log4j-api", "2.25.5"},
        {"org.xmlunit", "xmlunit-core", "2.10.0"},
    };

    @Test
    public void dependenciesAreAtOrAboveFixedVersions() throws Exception {
        List<String> vulnerable = new ArrayList<>();
        for (String[] m : MINIMUMS) {
            String path = "META-INF/maven/" + m[0] + "/" + m[1] + "/pom.properties";
            try (InputStream in = getClass().getClassLoader().getResourceAsStream(path)) {
                if (in == null) {
                    continue; // not on the classpath
                }
                Properties p = new Properties();
                p.load(in);
                String actual = p.getProperty("version");
                if (compare(actual, m[2]) < 0) {
                    vulnerable.add(m[0] + ":" + m[1] + " " + actual + " < " + m[2]);
                }
            }
        }
        assertTrue(vulnerable.isEmpty(), "Vulnerable dependency versions resolved:\n  "
            + String.join("\n  ", vulnerable));
    }

    private static int[] parts(String v) {
        List<Integer> out = new ArrayList<>();
        Matcher mt = Pattern.compile("\\d+").matcher(v);
        while (mt.find()) {
            out.add(Integer.parseInt(mt.group()));
        }
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    private static int compare(String a, String b) {
        int[] x = parts(a), y = parts(b);
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int xi = i < x.length ? x[i] : 0, yi = i < y.length ? y[i] : 0;
            if (xi != yi) {
                return Integer.compare(xi, yi);
            }
        }
        return 0;
    }
}
