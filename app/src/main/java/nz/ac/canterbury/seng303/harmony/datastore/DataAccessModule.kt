package nz.ac.canterbury.seng303.harmony.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.FlowPreview
import nz.ac.canterbury.seng303.harmony.models.AppSetting
import nz.ac.canterbury.seng303.harmony.models.DailyLog
import nz.ac.canterbury.seng303.harmony.models.Profile
import nz.ac.canterbury.seng303.harmony.viewmodel.DailyLogViewModel
import nz.ac.canterbury.seng303.harmony.viewmodel.SystemViewModel
import nz.ac.canterbury.seng303.harmony.viewmodel.ProfileViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_data")

@FlowPreview
val dataAccessModule = module {
    single<Storage<Profile>>(named("profile")) {
        PersistentStorage(
            gson = get(),
            type = object: TypeToken<List<Profile>>(){}.type,
            preferenceKey = stringPreferencesKey("profile"),
            dataStore = androidContext().dataStore
        )
    }

    single<Storage<AppSetting>>(named("appSetting")) {
        PersistentStorage(
            gson = get(),
            type = object : TypeToken<List<AppSetting>>() {}.type,
            preferenceKey = stringPreferencesKey("appSetting"),
            dataStore = androidContext().dataStore
        )
    }

    single<Storage<DailyLog>>(named("dailyLog")) {
        PersistentStorage(
            gson = get(),
            type = object : TypeToken<List<DailyLog>>() {}.type,
            preferenceKey = stringPreferencesKey("dailyLog"),
            dataStore = androidContext().dataStore
        )
    }


    single { Gson() }

    viewModel {
        ProfileViewModel(
            profileStorage = get(named("profile"))
        )
    }
    viewModel {
        SystemViewModel(
            appSettingsStorage = get(named("appSetting")),
            dailyLogStorage = get(named("dailyLog"))
        )
    }
    viewModel {
        DailyLogViewModel(
            dailyLogStorage = get(named("dailyLog"))
        )
    }
}