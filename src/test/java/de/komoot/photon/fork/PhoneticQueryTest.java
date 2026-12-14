package de.komoot.photon.fork;

import de.komoot.photon.query.BaseTesterQuery;
import de.komoot.photon.query.SimpleSearchRequest;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

class PhoneticQueryTest extends BaseTesterQuery {

    @BeforeEach
    void setup(@TempDir Path dataDirectory) throws IOException {
        setUpES(dataDirectory);
    }

    @ParameterizedTest
    @EnumSource(value = PhoneticEncoding.class, names = "OFF", mode = EnumSource.Mode.EXCLUDE)
    void testPhoneticMatching(PhoneticEncoding encoding) {
        // 'fredderikktun' is 4 edits from 'fredericton', out of reach for
        // fuzzy matching, but gets the same code from all encoders.
        setupDocs(createDoc("name", "Fredericton Airport")
                .addAddresses(Map.of("city", "Lincoln", "county", "Sunbury"), getProperties().getLanguages()));

        var soft = new SoftAssertions();
        // One word, several words of the name, name and address.
        for (var query : new String[]{"fredderikktun", "fredderikktun airport", "fredderikktun lincoln sunbury"}) {
            final var request = new SimpleSearchRequest();
            request.setQuery(query);
            soft.assertThat(search(request))
                    .withFailMessage("'%s' unexpectedly found without phonetic matching.", query)
                    .isEmpty();

            request.setTuning(new SearchTuning(encoding, SearchTuning.DEFAULT.lenientIfStrictBelow(),
                    SearchTuning.DEFAULT.lenientKeepsStrictTop()));
            soft.assertThat(search(request))
                    .withFailMessage("'%s' not found with phonetic=%s.", query, encoding.key())
                    .hasSize(1);
        }
        soft.assertAll();
    }
}
