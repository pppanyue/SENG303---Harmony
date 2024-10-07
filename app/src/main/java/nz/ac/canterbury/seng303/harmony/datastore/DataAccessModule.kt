package nz.ac.canterbury.seng303.harmony.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.FlowPreview
import nz.ac.canterbury.seng303.harmony.models.Profile
import nz.ac.canterbury.seng303.harmony.viewmodel.ProfileViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "profile_data")

@FlowPreview
val dataAccessModule = module {
    single<Storage<Profile>> {
        PersistentStorage(
            gson = get(),
            type = object: TypeToken<List<Profile>>(){}.type,
            preferenceKey = stringPreferencesKey("profile"),
            dataStore = androidContext().dataStore
        )
    }

    single { Gson() }

    viewModel {
        ProfileViewModel(
            profileStorage = get()
        )
    }
}