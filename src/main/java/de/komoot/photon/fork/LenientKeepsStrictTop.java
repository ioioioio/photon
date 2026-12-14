package de.komoot.photon.fork;

import de.komoot.photon.opensearch.OpenSearchResult;
import org.jspecify.annotations.NullMarked;
import org.opensearch.client.opensearch.core.SearchResponse;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

/** Lists the best strict results first, then the lenient ones. */
@NullMarked
public final class LenientKeepsStrictTop {
    private LenientKeepsStrictTop() {}

    /**
     * @param keep How many strict results to put first.
     * @param rank Scores and sorts one list of results.
     */
    public static List<OpenSearchResult> merge(SearchResponse<OpenSearchResult> strict,
                                               SearchResponse<OpenSearchResult> lenient,
                                               int keep,
                                               UnaryOperator<List<OpenSearchResult>> rank) {
        // Each list is ranked on its own: scores of different queries don't compare.
        final Map<OpenSearchResult, String> ids = new IdentityHashMap<>();
        final var kept = rank.apply(hits(strict, ids));
        final var merged = new ArrayList<>(kept.subList(0, Math.min(keep, kept.size())));

        final var seen = new HashSet<String>();
        merged.forEach(r -> seen.add(ids.get(r)));
        for (var r : rank.apply(hits(lenient, ids))) {
            if (seen.add(ids.get(r))) {
                merged.add(r);
            }
        }
        return merged;
    }

    private static List<OpenSearchResult> hits(SearchResponse<OpenSearchResult> response,
                                               Map<OpenSearchResult, String> ids) {
        final var out = new ArrayList<OpenSearchResult>();
        for (var hit : response.hits().hits()) {
            final var result = hit.source();
            if (result != null) {
                result.setOpensearchScore(hit.score());
                ids.put(result, hit.id());
                out.add(result);
            }
        }
        return out;
    }
}
