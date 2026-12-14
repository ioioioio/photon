package de.komoot.photon.fork;

import de.komoot.photon.query.BaseTesterQuery;
import de.komoot.photon.query.SimpleSearchRequest;
import de.komoot.photon.searcher.PhotonResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LenientKeepsStrictTopTest extends BaseTesterQuery {

    @BeforeEach
    void setup(@TempDir Path dataDirectory) throws IOException {
        setUpES(dataDirectory);
        // Important enough for the lenient query to rank it first.
        setupDocs(createDoc("name", "Grand Hotel").importance(0.9), createDoc("name", "Grand Hotline"));
    }

    private List<String> search(String query, int lenientIfStrictBelow, int lenientKeepsStrictTop) {
        final var request = new SimpleSearchRequest();
        request.setQuery(query);
        request.setTuning(new SearchTuning(PhoneticEncoding.OFF, lenientIfStrictBelow, lenientKeepsStrictTop));
        return search(request).stream().map(LenientKeepsStrictTopTest::name).toList();
    }

    private static String name(PhotonResult result) {
        return result.getLocalised("name", "default");
    }

    // For 'grand hotl', strict finds 'Grand Hotline' only. Lenient finds both, 'Grand Hotel' first.
    @ParameterizedTest
    @CsvSource({
            // Strict's top stays first, without being repeated.
            "grand hotl, 2, 1, 'Grand Hotline,Grand Hotel'",
            "grand hotl, 2, 5, 'Grand Hotline,Grand Hotel'",
            // Lenient replaces strict.
            "grand hotl, 2, 0, 'Grand Hotel,Grand Hotline'",
            // Lenient doesn't run.
            "grand hotl, 1, 1, 'Grand Hotline'",
            // Strict finds nothing to keep.
            "grand hotell, 1, 1, 'Grand Hotel,Grand Hotline'",
    })
    void testLenientKeepsStrictTop(String query, int lenientIfStrictBelow, int lenientKeepsStrictTop,
                                   String expected) {
        assertThat(search(query, lenientIfStrictBelow, lenientKeepsStrictTop))
                .containsExactly(expected.split(","));
    }
}
