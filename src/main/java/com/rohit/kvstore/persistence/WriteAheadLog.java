package com.rohit.kvstore.persistence;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class WriteAheadLog {

    private final Path file;

    public WriteAheadLog(String filePath) {

        this.file = Paths.get(filePath);

        try {

            Path parent =
                    file.toAbsolutePath().getParent();

            if (parent != null) {

                Files.createDirectories(parent);
            }

            if (!Files.exists(file)) {

                Files.createFile(file);
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to initialize WAL",
                    e
            );
        }
    }

    public synchronized void appendSet(
            String key,
            String value
    ) {

        append(
                "SET\t"
                        + encode(key)
                        + "\t"
                        + encode(value)
        );
    }

    public synchronized void appendDelete(
            String key
    ) {

        append(
                "DELETE\t"
                        + encode(key)
        );
    }

    public synchronized void appendClear() {

        append("CLEAR");
    }

    private void append(String record) {

        try (
                BufferedWriter writer =
                        Files.newBufferedWriter(
                                file,
                                StandardCharsets.UTF_8,
                                StandardOpenOption.CREATE,
                                StandardOpenOption.APPEND
                        )
        ) {

            writer.write(record);
            writer.newLine();

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to write to WAL",
                    e
            );
        }
    }

    public synchronized void replay(
            BiConsumer<String, String> setConsumer,
            Consumer<String> deleteConsumer,
            Runnable clearConsumer
    ) {

        if (!Files.exists(file)) {
            return;
        }

        try (
                BufferedReader reader =
                        Files.newBufferedReader(
                                file,
                                StandardCharsets.UTF_8
                        )
        ) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] parts =
                        line.split("\t", -1);

                switch (parts[0]) {

                    case "SET":

                        if (parts.length == 3) {

                            String key =
                                    decode(parts[1]);

                            String value =
                                    decode(parts[2]);

                            setConsumer.accept(
                                    key,
                                    value
                            );
                        }

                        break;

                    case "DELETE":

                        if (parts.length == 2) {

                            deleteConsumer.accept(
                                    decode(parts[1])
                            );
                        }

                        break;

                    case "CLEAR":

                        clearConsumer.run();

                        break;

                    default:

                        System.err.println(
                                "Ignoring invalid WAL record: "
                                        + line
                        );
                }
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to replay WAL",
                    e
            );
        }
    }

    private String encode(String value) {

        return value
                .replace("\\", "\\\\")
                .replace("\t", "\\t")
                .replace("\n", "\\n");
    }

    private String decode(String value) {

        StringBuilder result =
                new StringBuilder();

        boolean escaped = false;

        for (char c : value.toCharArray()) {

            if (escaped) {

                if (c == 't') {
                    result.append('\t');
                } else if (c == 'n') {
                    result.append('\n');
                } else {
                    result.append(c);
                }

                escaped = false;

            } else if (c == '\\') {

                escaped = true;

            } else {

                result.append(c);
            }
        }

        if (escaped) {
            result.append('\\');
        }

        return result.toString();
    }

    public Path getFile() {

        return file;
    }
}