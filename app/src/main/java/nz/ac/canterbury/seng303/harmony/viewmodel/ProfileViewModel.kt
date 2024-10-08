package nz.ac.canterbury.seng303.harmony.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import nz.ac.canterbury.seng303.harmony.datastore.Storage
import nz.ac.canterbury.seng303.harmony.models.Profile
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.harmony.models.Task
import kotlin.random.Random

class ProfileViewModel(private val profileStorage: Storage<Profile>) : ViewModel() {
    private val _profile = MutableStateFlow<Profile?>(null)
    val profile: StateFlow<Profile?> get() = _profile

    fun getProfile() = viewModelScope.launch {
        profileStorage.getAll()
            .map { it.firstOrNull() }
            .catch { Log.e("PROFILE_VIEW_MODEL", it.toString()) }
            .collect {_profile.emit(it)}
    }

    fun createProfile(name: String, sleepDuration: Float, tasks: List<Task>) = viewModelScope.launch {
        val profile = Profile(
            id = Random.nextInt(0, Int.MAX_VALUE),
            name = name,
            targetSleepDuration = sleepDuration,
            targetTasks = tasks,
        )
        profileStorage.insert(profile).catch { Log.e("PROFILE_VIEW_MODEL", "Could not insert profile") }
            .collect {}
    }

    // TODO: if register has been created, this can be removed (main purpose was to check that if a
    //  profile existed, then it will load the home page instead)
    fun loadDefaultProfileIfNoneExist() = viewModelScope.launch {
        val currentProfiles = profileStorage.getAll().first()
        if (currentProfiles.isEmpty()) {
            Log.d("PROFILE_VIEW_MODEL", "Inserting default profile...")
            val defaultProfile = Profile.create("John Doe", 8.0f, listOf())
            profileStorage.insert(defaultProfile)
                .catch { Log.w("PROFILE_VIEW_MODEL", "Could not insert default profile") }
                .collect {
                    Log.d("PROFILE_VIEW_MODEL", "Default profile inserted successfully")
                    _profile.emit(defaultProfile)
                }
        }
    }
}