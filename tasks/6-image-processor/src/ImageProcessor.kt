import kotlinx.coroutines.*
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.selects.select

typealias ImageGenerator = (query: String) -> ByteArray

class ImageProcessor(
    private val parallelism: Int,
    private val requests: ReceiveChannel<String>,
    private val publications: SendChannel<Pair<String, ByteArray>>,
    private val generator: ImageGenerator,
) {

    private val generated = mutableSetOf<String>()

    @OptIn(ExperimentalCoroutinesApi::class, DelicateCoroutinesApi::class)
    fun run(scope: CoroutineScope) {
        with(scope + Dispatchers.IO.limitedParallelism(parallelism)) {
            launch {
                while (!requests.isClosedForReceive) {
                    select {
                        requests.onReceive {
                            if (it !in generated) {
                                generated.add(it)
                                launch {
                                    publications.send(Pair(it, generator(it)))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
