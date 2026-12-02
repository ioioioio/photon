package de.komoot.photon.fork;

import de.komoot.photon.opensearch.DocFields;
import de.komoot.photon.opensearch.SearchQueryBuilder;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.opensearch.client.opensearch._types.FieldValue;
import org.opensearch.client.opensearch._types.query_dsl.FunctionBoostMode;
import org.opensearch.client.opensearch._types.query_dsl.FunctionScoreMode;
import org.opensearch.client.opensearch._types.query_dsl.FunctionScoreQuery;
import org.opensearch.client.opensearch._types.query_dsl.Operator;
import org.opensearch.client.opensearch._types.query_dsl.Query;

/** Query part that matches names by how they sound. */
@NullMarked
public class PhoneticQuery {

    private PhoneticQuery() {}

    /** Make the query also accept places whose name sounds like the text. */
    public static void extend(SearchQueryBuilder builder, @Nullable String text, SearchTuning tuning) {
        final var encoding = tuning.phonetic();
        if (text == null || encoding == PhoneticEncoding.OFF) {
            return;
        }

        final var original = builder.innerQuery.build().toQuery();
        builder.innerQuery = new FunctionScoreQuery.Builder()
                .scoreMode(FunctionScoreMode.Sum)
                .boostMode(FunctionBoostMode.Sum)
                .query(q -> q.disMax(d -> d.queries(original, soundsLike(text.strip(), encoding))));
    }

    /**
     * At least one word must sound like a word of the name. The others must
     * match too: either they all sound like the name, or they are found in
     * the name and address, with typos and a few missing words allowed.
     */
    private static Query soundsLike(String text, PhoneticEncoding encoding) {
        final var value = FieldValue.of(text);
        final var phoneticField = DocFields.COLLECTOR + ".name." + PhoneticIndex.subField(encoding);
        final var allField = DocFields.COLLECTOR + ".all";

        // Low boosts, so that matches by spelling rank higher.
        return Query.of(q -> q.bool(b -> b
                .must(anyWord -> anyWord.match(m -> m
                        .query(value)
                        .field(phoneticField)
                        .boost(0.1f)))
                .must(otherWords -> otherWords.disMax(d -> d
                        .queries(sound -> sound.match(m -> m
                                .query(value)
                                .field(phoneticField)
                                .operator(Operator.And)
                                .boost(0.05f)))
                        .queries(spelling -> spelling.match(m -> m
                                .query(value)
                                .field(allField + ".ngram")
                                .minimumShouldMatch("2<-1 6<-2")
                                .fuzziness("AUTO")
                                .prefixLength(2)
                                .boost(0.1f)))))
                .should(exact -> exact.match(m -> m
                        .query(value)
                        .field(allField)))
        ));
    }
}
