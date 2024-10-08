package nz.ac.canterbury.seng303.harmony.models

data class Profile(
    val id: Int, // identify the profile in PersistentStorage
    val name: String,
    val targetSleepDuration: Float,
    val targetTasks: MutableList<Task>
) : Identifiable {
    companion object {
        fun create(name: String, targetSleepDuration: Float, targetTasks: MutableList<Task>): Profile {
            return Profile(1, name, targetSleepDuration, targetTasks)
        }
    }

    override fun getIdentifier(): Int {
        return id
    }

    fun removeTask(task: Task) {
        targetTasks.remove(task)
    }

}