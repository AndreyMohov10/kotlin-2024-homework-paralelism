import kotlinx.coroutines.flow.*

fun Flow<Cutoff>.resultsFlow(): Flow<Results> {
    return this
        .scan(Results(emptyMap())) { acc, value ->
            Results(acc.results + Pair(value.number, value.time))
        }
        .drop(1)
}

fun Flow<Results>.scoreboard(): Flow<Scoreboard> {
    return this
        .map { results ->
            val list = results.results.toList().sortedBy { it.second }
            Scoreboard(
                List(list.size) { index ->
                    ScoreboardRow(index + 1, list[index].first, list[index].second)
                },
            )
        }
}
