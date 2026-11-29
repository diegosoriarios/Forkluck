package app.forkluck.ui.home

/**
 * The last request typed (or spoken) on Home. Results reads it when it opens so the craving and the
 * fridge field travel together without encoding free-text ingredients into a route argument.
 */
data class HomeRequest(
    val craving: String,
    val pantry: List<String>,
)

class HomeRequestStore {

    private var current: HomeRequest? = null

    fun put(request: HomeRequest) {
        current = request
    }

    fun last(): HomeRequest? = current
}
