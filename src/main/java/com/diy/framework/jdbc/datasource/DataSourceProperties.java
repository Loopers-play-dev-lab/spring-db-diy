package com.diy.framework.jdbc.datasource;

import static java.util.Objects.requireNonNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

public record DataSourceProperties(String url, String username, String password) {
    public static DataSourceProperties load(String resource) {
        Properties props = new Properties();
        try (InputStream in = DataSourceProperties.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Resource not found: " + resource);
            }
            props.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new DataSourceProperties(
                requireNonNull(props.getProperty("datasource.url"), "Missing property: datasource.url"),
                requireNonNull(props.getProperty("datasource.username"), "Missing property: datasource.username"),
                requireNonNull(props.getProperty("datasource.password"), "Missing property: datasource.password"));
    }

    @Override
    public String toString() {
        return "DataSourceProperties[url=" + url + ", username=" + username + ", password=****]";
    }
}
