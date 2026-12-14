package de.komoot.photon.fork;

import org.jspecify.annotations.NullMarked;

/**
 * Search settings added by the fork.
 *
 * @param phonetic             Encoding for matching names by sound.
 * @param lenientIfStrictBelow Run the lenient query when the strict one finds fewer results.
 */
@NullMarked
public record SearchTuning(PhoneticEncoding phonetic, int lenientIfStrictBelow) {
    /** Same behaviour as upstream. */
    public static final SearchTuning DEFAULT = new SearchTuning(PhoneticEncoding.OFF, 1);
}
