package com.rohit.kvstore.client;

import java.io.*;
import java.net.Socket;

public class KeyValueClient {

    private static final String HOST =
            "localhost";

    private static final int PORT =
            6379;

    public static void main(
            String[] args
    ) {

        try (
                Socket socket =
                        new Socket(
                                HOST,
                                PORT
                        );

                BufferedReader serverReader =
                        new BufferedReader(
                                new InputStreamReader(
                                        socket.getInputStream()
                                )
                        );

                BufferedReader consoleReader =
                        new BufferedReader(
                                new InputStreamReader(
                                        System.in
                                )
                        );

                PrintWriter writer =
                        new PrintWriter(
                                socket.getOutputStream(),
                                true
                        )
        ) {

            System.out.println(
                    serverReader.readLine()
            );

            System.out.println(
                    serverReader.readLine()
            );

            while (true) {

                System.out.print("> ");

                String command =
                        consoleReader.readLine();

                if (command == null) {
                    break;
                }

                writer.println(command);

                String response =
                        serverReader.readLine();

                System.out.println(response);

                if (command
                        .equalsIgnoreCase("QUIT")) {

                    break;
                }
            }

        } catch (IOException e) {

            System.err.println(
                    "Unable to connect to server."
            );

            System.err.println(
                    "Make sure the server is running."
            );

            System.err.println(
                    e.getMessage()
            );
        }
    }
}