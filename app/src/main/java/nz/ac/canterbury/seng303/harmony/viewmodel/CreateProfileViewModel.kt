package nz.ac.canterbury.seng303.harmony.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.State
import nz.ac.canterbury.seng303.harmony.models.Task

class CreateProfileViewModel: ViewModel() {

    private val _name = mutableStateOf("")
    val name: State<String> get() = _name

    private val _targetTasks = mutableStateOf(List(2) { Task.create("", false) })
    val targetTasks: State<List<Task>> get() = _targetTasks

    private val _nameError = mutableStateOf(false)
    val nameError: State<Boolean> get() = _nameError

    private val _sleepError = mutableStateOf(false)
    val sleepError: State<Boolean> get() = _sleepError

    private val _tasksError = mutableStateOf(false)
    val tasksError: State<Boolean> get() = _tasksError
}