import kotlinx.coroutines.*

suspend fun endlessRun(runApi: suspend () -> Unit) {
    try {
        runApi()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        println(e.message)
        endlessRun(runApi)
    }
}

fun CoroutineScope.runApplication(
    runUI: suspend () -> Unit,
    runApi: suspend () -> Unit,
) {
    launch { endlessRun(runApi) }
    launch { runUI() }
}
