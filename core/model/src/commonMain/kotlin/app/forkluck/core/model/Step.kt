package app.forkluck.core.model

/**
 * One method step. [durationMinutes] is null unless the step declares a duration; cook mode shows
 * it as a static label, never as a running timer.
 */
data class Step(
    val number: Int,
    val instruction: String,
    val durationMinutes: Int? = null,
)
