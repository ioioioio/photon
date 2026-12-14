# About this fork

Fork of [komoot/photon](https://github.com/komoot/photon) that exposes search
settings as request parameters.

## Commits

Fork commits are prefixed with `[fork]` to tell them apart with upstream ones.

## Search parameters

Defaults behave like upstream.

| Parameter                  | Values                                         | Default | Effect                                                                                                                                                |
|----------------------------|------------------------------------------------|---------|-------------------------------------------------------------------------------------------------------------------------------------------------------|
| `phonetic`                 | `off`, `soundex`, `double_metaphone`, `nysiis` | `off`   | The [lenient query](#strict-and-lenient-queries) also matches names that sound like the query.                                                        |
| `lenient_if_strict_below`  | `0` or more                                    | `1`     | Run the [lenient query](#strict-and-lenient-queries) when the strict one finds fewer places. `0` never runs it.                                       |
| `lenient_keeps_strict_top` | `0` or more                                    | `0`     | When the [lenient query](#strict-and-lenient-queries) runs, list this many of the best strict results before its results. `0` lists only its results. |

## Strict and lenient queries

photon searches in two steps. A strict query first requires every word to
match exactly. If it finds fewer places than `lenient_if_strict_below` (by
default, none), a lenient query runs instead. It allows typos and a missing
word, and its results replace the strict ones, unless
`lenient_keeps_strict_top` keeps the best few strict results first.

To always run the lenient query, set `lenient_if_strict_below` to a large
number, such as `1000000`.

## Optional: running on an external OpenSearch cluster

- Install the phonetic plugin on every node:
  `bin/opensearch-plugin install analysis-phonetic`