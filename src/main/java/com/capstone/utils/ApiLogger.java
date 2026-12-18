package com.capstone.utils;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/** Provides the stream that Rest Assured writes request/response logs to. */
public final class ApiLogger {

    private static PrintStream stream;

    private ApiLogger() { }

    public static synchronized PrintStream stream() {
        if (stream == null) {
            try {
                Files.createDirectories(Paths.get("target", "api-logs"));
                stream = new PrintStream(new FileOutputStream("target/api-logs/api-log.txt"), true);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return stream;
    }
}
