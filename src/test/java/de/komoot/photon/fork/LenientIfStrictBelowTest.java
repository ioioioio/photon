package de.komoot.photon.fork;

import de.komoot.photon.query.BaseTesterQuery;
import de.komoot.photon.query.SimpleSearchRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class LenientIfStrictBelowTest extends BaseTesterQuery {

    @BeforeEach
    void setup(@TempDir Path dataDirectory) throws IOException {
        setUpES(dataDirectory);
        setupDocs(createDoc("name", "Grand Hotel"), createDoc("name", "Grand Hotline"));
    }

    @ParameterizedTest
    @CsvSource({
            // Strict finds 'Grand Hotline', lenient finds both.
            "grand hotl, 0, 1",
            "grand hotl, 1, 1",
            "grand hotl, 2, 2",
            // Strict finds nothing, lenient finds both.
            "grand hotell, 0, 0",
            "grand hotell, 1, 2",
    })
    void testLenientIfStrictBelow(String query, int lenientIfStrictBelow, int expected) {
        final var request = new SimpleSearchRequest();
        request.setQuery(query);
        request.setTuning(new SearchTuning(PhoneticEncoding.OFF, lenientIfStrictBelow,
                SearchTuning.DEFAULT.lenientKeepsStrictTop()));

        assertThat(search(request)).hasSize(expected);
    }
}
