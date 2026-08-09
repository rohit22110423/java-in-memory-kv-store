package com.rohit.kvstore.protocol;

public class CommandParser {

    public static String[] parse(
            String command
    ) {

        if (command == null ||
                command.trim().isEmpty()) {

            return new String[0];
        }

        /*
         * Limit of 3 allows values to contain spaces.
         *
         * SET name Rohit Kumar
         *
         * becomes:
         *
         * SET
         * name
         * Rohit Kumar
         */

        return command
                .trim()
                .split("\\s+", 3);
    }
}