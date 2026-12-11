package br.edu.turismo.repository;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.List;

final class PropertyFiles {
    private PropertyFiles() { }

    static List<String> readLines(Path file) throws IOException {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (CharacterCodingException exception) {
            Charset legacyCharset = Charset.defaultCharset();
            if (!legacyCharset.equals(StandardCharsets.UTF_8)) {
                try { return Files.readAllLines(file, legacyCharset); }
                catch (CharacterCodingException ignored) { }
            }
            return Files.readAllLines(file, Charset.forName("windows-1252"));
        }
    }

    static void storeAtomically(Path target, Properties properties, String comment) throws IOException {
        Path temporary = Files.createTempFile(target.getParent(), ".record-", ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                properties.store(writer, comment);
            }
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
