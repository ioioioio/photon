# About this fork

Fork of [komoot/photon](https://github.com/komoot/photon) that exposes search
settings as request parameters.

## Commits

Fork commits are prefixed with `[fork]` to tell them apart with upstream ones.

## Search parameters

Defaults behave like upstream.

| Parameter  | Values                                         | Default | Effect                                                                                         |
|------------|------------------------------------------------|---------|------------------------------------------------------------------------------------------------|
| `phonetic` | `off`, `soundex`, `double_metaphone`, `nysiis` | `off`   | The [lenient query](#strict-and-lenient-queries) also matches names that sound like the query. |

## Strict and lenient queries

photon searches in two steps. A strict query first requires every word to
match exactly. If it finds nothing, a lenient query allows typos and a missing
word.

## Optional: running on an external OpenSearch cluster

- Install the phonetic plugin on every node:
  `bin/opensearch-plugin install analysis-phonetic`