package de.komoot.photon.fork;

import de.komoot.photon.App;
import de.komoot.photon.PhotonDoc;
import de.komoot.photon.api.ApiBaseTester;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SearchTuningApiTest extends ApiBaseTester {

    @BeforeAll
    void setUp(@TempDir Path dataDirectory) throws Exception {
        setUpES(dataDirectory);
        setupDocs(new PhotonDoc()
                .placeId("1000").osmType("N").osmId(1000).tagKey("place").tagValue("city")
                .centroid(makePoint(-66.6431, 45.9636))
                .names(makeDocNames("name", "Fredericton")));
        startAPI();
    }

    @AfterAll
    @Override
    public void tearDown() {
        App.shutdown();
        shutdownES();
    }

    private void assertResults(String url, int expected) throws Exception {
        assertThatJson(readURL(url)).isObject()
                .node("features").isArray().hasSize(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"soundex", "double_metaphone", "nysiis", "Double_Metaphone"})
    void testPhonetic(String value) throws Exception {
        assertResults("/api?q=fredderikktun&phonetic=" + value, 1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "&phonetic=off"})
    void testPhoneticOff(String parameter) throws Exception {
        assertResults("/api?q=fredderikktun" + parameter, 0);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api?q=Fredericton&phonetic=", "/api?q=Fredericton&phonetic=klingon",
                            "/reverse?lat=45.9&lon=-66.6&phonetic=soundex"})
    void testBadPhonetic(String url) {
        assertHttpResponseCode(url, 400);
    }

    @ParameterizedTest
    @CsvSource({"'', 1", "&lenient_if_strict_below=1, 1", "&lenient_if_strict_below=0, 0"})
    void testLenientIfStrictBelow(String parameter, int expected) throws Exception {
        // Only the lenient query finds it.
        assertResults("/api?q=fredderikktun&phonetic=soundex" + parameter, expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api?q=Fredericton&lenient_if_strict_below=-1",
                            "/api?q=Fredericton&lenient_if_strict_below=many",
                            "/reverse?lat=45.9&lon=-66.6&lenient_if_strict_below=1"})
    void testBadLenientIfStrictBelow(String url) {
        assertHttpResponseCode(url, 400);
    }

    @ParameterizedTest
    @CsvSource({"'', 1", "&lenient_keeps_strict_top=0, 1", "&lenient_keeps_strict_top=3, 1"})
    void testLenientKeepsStrictTop(String parameter, int expected) throws Exception {
        // Both queries find it, but it is listed once.
        assertResults("/api?q=Fredericton&lenient_if_strict_below=2" + parameter, expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api?q=Fredericton&lenient_keeps_strict_top=-1",
                            "/api?q=Fredericton&lenient_keeps_strict_top=many",
                            "/reverse?lat=45.9&lon=-66.6&lenient_keeps_strict_top=1"})
    void testBadLenientKeepsStrictTop(String url) {
        assertHttpResponseCode(url, 400);
    }
}
