package de.komoot.photon.fork;

import org.jspecify.annotations.NullMarked;
import org.opensearch.client.opensearch._types.analysis.PhoneticEncoder;
import org.opensearch.client.opensearch._types.analysis.PhoneticLanguage;
import org.opensearch.client.opensearch._types.analysis.PhoneticNameType;
import org.opensearch.client.opensearch._types.analysis.PhoneticRuleType;
import org.opensearch.client.opensearch._types.mapping.IndexOptions;
import org.opensearch.client.opensearch._types.mapping.Property;
import org.opensearch.client.opensearch.indices.IndexSettingsAnalysis;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Index fields and analyzers for phonetic matching, one set per encoding. */
@NullMarked
public class PhoneticIndex {

    private PhoneticIndex() {}

    /** Name of the field holding the codes of the given encoding. */
    public static String subField(PhoneticEncoding encoding) {
        return "phonetic_" + encoding.key();
    }

    /** One field per encoding. */
    public static Map<String, Property> fields() {
        final Map<String, Property> fields = new HashMap<>();
        for (var encoding : PhoneticEncoding.values()) {
            if (encoding != PhoneticEncoding.OFF) {
                final String sub = subField(encoding);
                fields.put(sub, Property.of(f -> f.text(p -> p
                        .index(true)
                        .norms(false)
                        .indexOptions(IndexOptions.Freqs)
                        .analyzer("index_name_" + sub)
                        .searchAnalyzer("search_" + sub)
                )));
            }
        }
        return fields;
    }

    /**
     * Text is split into words and normalised before encoding: the encoders
     * ignore letters they don't know, so 'ü' must become 'u' first.
     */
    public static void addAnalyzers(IndexSettingsAnalysis.Builder settings, List<String> normalizationFilters) {
        for (var encoding : PhoneticEncoding.values()) {
            if (encoding == PhoneticEncoding.OFF) {
                continue;
            }
            final String filter = subField(encoding);

            settings.filter(filter, f -> f.definition(d -> d
                    .phonetic(p -> {
                        p.encoder(switch (encoding) {
                                    case SOUNDEX -> PhoneticEncoder.Soundex;
                                    case DOUBLE_METAPHONE -> PhoneticEncoder.DoubleMetaphone;
                                    case NYSIIS -> PhoneticEncoder.Nysiis;
                                    case OFF -> throw new IllegalStateException();
                                })
                                .replace(true)
                                // Only used by beider_morse, but the client requires them.
                                .languageset(PhoneticLanguage.Any)
                                .nameType(PhoneticNameType.Generic)
                                .ruleType(PhoneticRuleType.Approx);
                        if (encoding == PhoneticEncoding.DOUBLE_METAPHONE) {
                            // Default is 4, which puts many long names together.
                            p.maxCodeLen(6);
                        }
                        return p;
                    })
            ));

            settings.analyzer("index_name_" + filter, f -> f.custom(d -> d
                    .charFilter("normalize_apostrophes")
                    .tokenizer("collection_split")
                    .filter("delimited_term_freq", "delimiter_whitespace")
                    .filter(normalizationFilters)
                    .filter(filter, "unique")
            ));

            settings.analyzer("search_" + filter, f -> f.custom(d -> d
                    .charFilter("normalize_apostrophes")
                    .tokenizer("search_tokenizer")
                    .filter(normalizationFilters)
                    .filter("delimiter_search", filter)
            ));
        }
    }
}
