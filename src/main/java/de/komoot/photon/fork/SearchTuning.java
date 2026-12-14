package de.komoot.photon.fork;

import org.jspecify.annotations.NullMarked;

/**
 * Search settings added by the fork.
 *
 * @param phonetic              Encoding for matching names by sound.
 * @param lenientIfStrictBelow  Run the lenient query when the strict one finds fewer results.
 * @param lenientKeepsStrictTop How many of the best strict results to list before the lenient ones.
 *                              With 0, the lenient results replace the strict ones.
 */
@NullMarked
public record SearchTuning(PhoneticEncoding phonetic, int lenientIfStrictBelow, int lenientKeepsStrictTop) {
    /** Same behaviour as upstream. */
    public static final SearchTuning DEFAULT = new SearchTuning(PhoneticEncoding.OFF, 1, 0);
}
