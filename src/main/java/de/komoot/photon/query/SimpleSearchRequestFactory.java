package de.komoot.photon.query;

import de.komoot.photon.analyzer.normalization.Normalizer;
import de.komoot.photon.fork.SearchTuningFactory;
import io.javalin.http.Context;
import org.jspecify.annotations.NullMarked;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@NullMarked
public class SimpleSearchRequestFactory extends SearchRequestFactoryBase implements RequestFactory<SimpleSearchRequest> {
    private static final Set<String> FREE_SEARCH_PARAMETERS =
            Stream.of(SEARCH_PARAMETERS, Set.of("q", "countrycode"), SearchTuningFactory.PARAMETERS)
                    .flatMap(Set::stream)
                    .collect(Collectors.toSet());

    public SimpleSearchRequestFactory(Set<String> supportedLanguages, String defaultLanguage, int maxResults, boolean supportGeometries, Normalizer normalizer) {
        super(supportedLanguages, defaultLanguage, maxResults, supportGeometries, normalizer);
    }

    public SimpleSearchRequest create(Context context) {
        checkParams(context, FREE_SEARCH_PARAMETERS);

        final var request = new SimpleSearchRequest();
        completeSearchRequest(request, context);
        request.setCountryCodes(context.queryParamsAsClass("countrycode", String.class).get());
        request.setTuning(SearchTuningFactory.create(context));

        var query = context.queryParamAsClass("q", String.class).getOrDefault("");
        if (query.isBlank()) {
            if (request.getIncludeCategories().isEmpty()) {
                throw new BadRequestException(400, "q parameter is required when no include categories are specified");
            }
        } else {
            request.setQuery(normalizer.transform(query));
        }

        return request;
    }
}
