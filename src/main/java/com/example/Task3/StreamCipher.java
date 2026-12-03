package com.example.Task3;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.util.logging.*;

public class StreamCipher {
    private static final Logger LOGGER = Logger.getLogger(StreamCipher.class.getName());

    static {
        try {
            LOGGER.setUseParentHandlers(false);
            LOGGER.setLevel(Level.ALL);

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.WARNING);
            LOGGER.addHandler(consoleHandler);

            FileHandler fileHandler = new FileHandler("crypto_app.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.INFO);
            LOGGER.addHandler(fileHandler);

        } catch (IOException e) {
            System.err.println("Failed to initialize logger file handler: " + e.getMessage());
        }
    }

    void main() {
        LOGGER.info("Application started");

        ResourceBundle.Control noFallback = ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);
        ResourceBundle messages = ResourceBundle.getBundle("location.messages", Locale.ROOT, noFallback);

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print(messages.getString("prompt.language"));
            String language = scanner.nextLine().trim().toLowerCase();

            if (language.isEmpty()) {
                LOGGER.warning("Empty language code provided by user");
                System.out.println(messages.getString("error.empty_language"));
                return;
            }

            try {
                Locale currentLocale = Locale.of(language);
                messages = ResourceBundle.getBundle("location.messages", currentLocale, noFallback);
            } catch (MissingResourceException e) {
                LOGGER.warning("Unsupported language '" + language + "', falling back to default.");
                messages = ResourceBundle.getBundle("location.messages", Locale.ROOT, noFallback);
            }

            System.out.print(messages.getString("prompt.file_path"));
            String filePath = scanner.nextLine().trim();

            if (filePath.isEmpty()) {
                LOGGER.warning("Empty file path provided by user");
                System.out.println(messages.getString("error.empty_file_path"));
                return;
            }

            LOGGER.fine("Target source file path: " + filePath);

            String encrypted = "src/main/resources/static/encrypted.txt";
            String decrypted = "src/main/resources/static/decrypted.txt";
            char keyChar = '\u0001';

            try {
                LOGGER.info("Starting encryption process for: " + filePath);
                System.out.println(MessageFormat.format(messages.getString("status.encrypting"), filePath));
                encrypt(filePath, encrypted, keyChar);

                LOGGER.info("File successfully encrypted into: " + encrypted);
                System.out.println(MessageFormat.format(messages.getString("status.encrypted"), encrypted));

                LOGGER.info("Starting decryption process for: " + encrypted);
                System.out.println(MessageFormat.format(messages.getString("status.decrypting"), encrypted));
                decrypt(encrypted, decrypted, keyChar);

                LOGGER.info("File successfully decrypted into: " + decrypted);
                System.out.println(MessageFormat.format(messages.getString("status.decrypted"), decrypted));

            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "I/O error during file processing: " + e.getMessage(), e);
                System.err.println(MessageFormat.format(messages.getString("error.io"), e.getMessage()));
            } finally {
                LOGGER.info("Application finished");
                System.out.println(messages.getString("status.finished"));
            }
        }
    }

    static class EncryptFilterWriter extends FilterWriter {
        private final char key;

        protected EncryptFilterWriter(Writer out, char key) {
            super(out);
            this.key = key;
        }

        @Override
        public void write(int c) throws IOException {
            super.write((char) (c + key));
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            char[] encryptedChars = new char[len];
            for (int i = 0; i < len; i++) {
                encryptedChars[i] = (char) (cbuf[off + i] + key);
            }
            super.write(encryptedChars, 0, len);
        }

        @Override
        public void write(String str, int off, int len) throws IOException {
            write(str.toCharArray(), off, len);
        }
    }

    static class DecryptFilterReader extends FilterReader {
        private final char key;

        protected DecryptFilterReader(Reader in, char key) {
            super(in);
            this.key = key;
        }

        @Override
        public int read() throws IOException {
            int c = super.read();
            return (c == -1) ? -1 : (char) (c - key);
        }

        @Override
        public int read(char[] cbuf, int off, int len) throws IOException {
            int count = super.read(cbuf, off, len);
            if (count == -1) {
                return -1;
            }
            for (int i = off; i < off + count; i++) {
                cbuf[i] = (char) (cbuf[i] - key);
            }
            return count;
        }
    }

    public static void encrypt(String sourceFile, String encryptedFile, char keyChar) throws IOException {
        try (Reader reader = new FileReader(sourceFile, StandardCharsets.UTF_8);
             Writer writer = new EncryptFilterWriter(new FileWriter(encryptedFile, StandardCharsets.UTF_8), keyChar)) {
            char[] buffer = new char[1024];
            int bytesRead;
            while ((bytesRead = reader.read(buffer)) != -1) {
                LOGGER.finest("Encrypting chunk of " + bytesRead + " chars");
                writer.write(buffer, 0, bytesRead);
            }
        }
    }

    public static void decrypt(String encryptedFile, String decryptedFile, char keyChar) throws IOException {
        try (Reader reader = new DecryptFilterReader(new FileReader(encryptedFile, StandardCharsets.UTF_8), keyChar);
             Writer writer = new FileWriter(decryptedFile, StandardCharsets.UTF_8)) {
            char[] buffer = new char[1024];
            int bytesRead;
            while ((bytesRead = reader.read(buffer)) != -1) {
                LOGGER.finest("Decrypting chunk of " + bytesRead + " chars");
                writer.write(buffer, 0, bytesRead);
            }
        }
    }
}