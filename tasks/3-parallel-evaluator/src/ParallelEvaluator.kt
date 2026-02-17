import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.*

class ParallelEvaluator {
    suspend fun run(task: Task, n: Int, context: CoroutineContext) {
        var exception: TaskEvaluationException? = null
        with(
            CoroutineScope(
                context + CoroutineExceptionHandler { _, throwable ->
                    exception = TaskEvaluationException(throwable)
                },
            ),
        ) {
            List(n) { i ->
                launch {
                    task.run(i)
                }
            }.joinAll()
        }
        exception?.let { throw it }
    }
}
