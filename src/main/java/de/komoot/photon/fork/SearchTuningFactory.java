package de.komoot.photon.fork;

import io.javalin.http.Context;
import org.jspecify.annotations.NullMarked;

import java.util.Set;

/** Reads the search settings from the URL parameters. */
@NullMarked
public class SearchTuningFactory {
    private static final String PHONETIC = "phonetic";
    private static final String LENIENT_IF_STRICT_BELOW = "lenient_if_strict_below";
    private static final String LENIENT_KEEPS_STRICT_TOP = "lenient_keeps_strict_top";

    public static final Set<String> PARAMETERS = Set.of(PHONETIC, LENIENT_IF_STRICT_BELOW, LENIENT_KEEPS_STRICT_TOP);

    private SearchTuningFactory() {}

    public static SearchTuning create(Context context) {
        return new SearchTuning(phonetic(context), lenientIfStrictBelow(context), lenientKeepsStrictTop(context));
    }

    private static PhoneticEncoding phonetic(Context context) {
        final var key = context.queryParamAsClass(PHONETIC, String.class)
                .check(p -> p == null || PhoneticEncoding.fromKey(p).isPresent(),
                        "Unknown phonetic encoding. Available: " + PhoneticEncoding.keys())
                .getOrDefault(SearchTuning.DEFAULT.phonetic().key());
        return PhoneticEncoding.fromKey(key).orElseThrow();
    }

    private static int lenientIfStrictBelow(Context context) {
        return context.queryParamAsClass(LENIENT_IF_STRICT_BELOW, Integer.class)
                .check(n -> n == null || n >= 0, "Must not be negative.")
                .getOrDefault(SearchTuning.DEFAULT.lenientIfStrictBelow());
    }

    private static int lenientKeepsStrictTop(Context context) {
        return context.queryParamAsClass(LENIENT_KEEPS_STRICT_TOP, Integer.class)
                .check(n -> n == null || n >= 0, "Must not be negative.")
                .getOrDefault(SearchTuning.DEFAULT.lenientKeepsStrictTop());
    }
}
