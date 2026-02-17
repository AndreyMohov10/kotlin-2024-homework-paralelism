import kotlinx.coroutines.*

class SequentialProcessor(private val handler: (String) -> String) : TaskProcessor {
    @OptIn(ExperimentalCoroutinesApi::class, DelicateCoroutinesApi::class)
    private val coroutineContext = newSingleThreadContext("processor")
    override suspend fun process(argument: String): String {
        return withContext(coroutineContext) {
            handler(argument)
        }
    }

    override fun close() {
        coroutineContext.close()
    }
}
