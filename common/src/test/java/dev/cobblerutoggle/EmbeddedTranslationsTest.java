package dev.cobblerutoggle;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The mod only loads the files named in {@code index.txt}: a translation missing there would silently do nothing. */
class EmbeddedTranslationsTest {
    private static final String DIR = "/cobblerutoggle/ru/";
    private static final Pattern KEY = Pattern.compile("(?m)^\\s*\"((?:[^\"\\\\]|\\\\.)+)\"\\s*:");

    @Test
    void indexListsEveryTranslationOnce() throws Exception {
        List<String> index = index();
        assertEquals(index.size(), new HashSet<>(index).size(), "duplicate lines in index.txt");
        Path dir = Path.of(EmbeddedTranslationsTest.class.getResource(DIR + "index.txt").toURI()).getParent();
        try (Stream<Path> files = Files.list(dir)) {
            Set<String> onDisk = files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5)).collect(Collectors.toCollection(TreeSet::new));
            assertEquals(onDisk, new TreeSet<>(index));
        }
    }

    @Test
    void filesHaveNoRepeatedKeys() throws IOException {
        for (String ns : index()) {
            Set<String> seen = new HashSet<>();
            Matcher m = KEY.matcher(read(ns + ".json"));
            while (m.find()) {
                assertTrue(seen.add(m.group(1)), ns + ": repeated key " + m.group(1));
            }
            assertFalse(seen.isEmpty(), ns + " has no keys");
        }
    }

    private static List<String> index() throws IOException {
        return Arrays.stream(read("index.txt").split("\\R")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private static String read(String name) throws IOException {
        try (InputStream in = EmbeddedTranslationsTest.class.getResourceAsStream(DIR + name)) {
            assertNotNull(in, name + " is missing");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
