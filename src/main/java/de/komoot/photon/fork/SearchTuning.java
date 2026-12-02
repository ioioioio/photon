package de.komoot.photon.fork;

import org.jspecify.annotations.NullMarked;

/** Search settings added by the fork. */
@NullMarked
public record SearchTuning(PhoneticEncoding phonetic) {
    /** Same behaviour as upstream. */
    public static final SearchTuning DEFAULT = new SearchTuning(PhoneticEncoding.OFF);
}
