package nz.ac.canterbury.seng303.harmony.datastore

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import nz.ac.canterbury.seng303.harmony.models.Identifiable
import java.lang.reflect.Type

class PersistentStorage<T>(
    private val gson: Gson,
    private val type: Type,
    private val dataStore: DataStore<Preferences>,
    private val preferenceKey: Preferences.Key<String>
) : Storage <T> where T: Identifiable {

    override fun insert(data: T): Flow<Int> {
        return flow {
            val cachedDataClone = getAll().first().toMutableList()
            cachedDataClone.add(data)
            dataStore.edit {
                val jsonString = gson.toJson(cachedDataClone, type)
                it[preferenceKey] = jsonString
            }
            emit(OPERATION_SUCCESS)
        }.flowOn(Dispatchers.IO)
    }

    override fun insertAll(data: List<T>): Flow<Int> {
        return flow {
            val cachedDataClone = getAll().first().toMutableList()
            cachedDataClone.addAll(data)
            dataStore.edit {
                val jsonString = gson.toJson(cachedDataClone, type)
                it[preferenceKey] = jsonString
            }
            emit(OPERATION_SUCCESS)
        }.flowOn(Dispatchers.IO)
    }


    override fun getAll(): Flow<List<T>> {
        Log.w("PersistentStorage", "Calling getAll.")

        return dataStore.data.map { preferences ->
            val jsonString = preferences[preferenceKey] ?: EMPTY_JSON_STRING
            val elements = gson.fromJson<List<T>>(jsonString, type)
            elements
        }
    }

    override fun edit(identifier: Int, data: T): Flow<Int> {
        return flow {
            val cachedDataClone = getAll().first().toMutableList()
            val index = cachedDataClone.indexOfFirst { it.getIdentifier() == identifier }
            if (index != -1) {
                cachedDataClone[index] = data
                dataStore.edit {
                    val jsonString = gson.toJson(cachedDataClone, type)
                    it[preferenceKey] = jsonString
                }
                emit(OPERATION_SUCCESS)
            } else {
                emit(OPERATION_FAILURE)
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun get(where: (T) -> Boolean): Flow<T> {
        return flow {
            val data = getAll().first().firstOrNull(where)
            if (data != null) {
                emit(data)
            } else {
                Log.w("PersistentStorage", "No element found matching the predicate.")
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun delete(identifier: Int): Flow<Int> {
        return flow {
            val cachedDataClone = getAll().firstOrNull()?.toMutableList() ?: mutableListOf()

            if (cachedDataClone.any { it.getIdentifier() == identifier }) {
                val updatedData = cachedDataClone.filterNot { it.getIdentifier() == identifier }
                dataStore.edit {
                    val jsonString = gson.toJson(updatedData, type)
                    it[preferenceKey] = jsonString
                }
                emit(OPERATION_SUCCESS)
            } else {
                emit(OPERATION_FAILURE)
            }
        }.flowOn(Dispatchers.IO)
    }


    companion object {
        private const val OPERATION_SUCCESS = 1
        private const val OPERATION_FAILURE = -1
        private const val EMPTY_JSON_STRING = "[]"
    }
}
