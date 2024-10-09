package nz.ac.canterbury.seng303.harmony.models

import java.time.LocalDate

data class Profile(
    val id: Int, // identify the profile in PersistentStorage
    val name: String,
    val targetSleepDuration: Int, // now it is in minutes
    val targetTasks: MutableList<Task>,
    var lastLogin: LocalDate
) : Identifiable {
    companion object {
        fun create(name: String, targetSleepDuration: Int, targetTasks: MutableList<Task>): Profile {
            return Profile(1, name, targetSleepDuration, targetTasks, LocalDate.now())
        }
    }

    fun getTargetSleepDurationHours() : Int {
        return targetSleepDuration / 60
    }

    fun getTargetSleepDurationMinutes(): Int {
        return targetSleepDuration % 60
    }

    override fun getIdentifier(): Int {
        return id
    }

    fun removeTask(task: Task) {
        targetTasks.remove(task)
    }

}