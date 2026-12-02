package de.komoot.photon.fork;

import org.jspecify.annotations.NullMarked;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/** Algorithms that encode words by how they sound. */
@NullMarked
public enum PhoneticEncoding {
    OFF, SOUNDEX, DOUBLE_METAPHONE, NYSIIS;

    /** The encoding's name in lower case. */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<PhoneticEncoding> fromKey(String key) {
        return Arrays.stream(values())
                .filter(e -> e.key().equals(key.strip().toLowerCase(Locale.ROOT)))
                .findFirst();
    }

    /** All keys, comma-separated. */
    public static String keys() {
        return Arrays.stream(values()).map(PhoneticEncoding::key).collect(Collectors.joining(", "));
    }
}
