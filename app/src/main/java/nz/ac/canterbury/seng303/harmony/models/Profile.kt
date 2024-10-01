package nz.ac.canterbury.seng303.harmony.models

data class Profile(
    val id: Int, // identify the profile in PersistentStorage
    val name: String,
    val targetSleepDuration: Int, // or float
    val targetTasks: List<Task>
) : Identifiable {
    companion object {
        fun create(name: String, targetSleepDuration: Int, targetTasks: List<Task>): Profile {
            return Profile(1, name, targetSleepDuration, targetTasks)
        }
    }

    override fun getIdentifier(): Int {
        return id;
    }

}