package nz.ac.canterbury.seng303.harmony.models

data class Task (
    var description: String,
    var isDone: Boolean

) {
    companion object {
        fun create(description: String, isDone: Boolean): Task {
            return Task(description, isDone)
        }
    }

}