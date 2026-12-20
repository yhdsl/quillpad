package org.qosp.notes.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
// change: begin - persist the drawer selection in DataStore.
import androidx.datastore.preferences.core.edit
// change: end
import androidx.datastore.preferences.core.emptyPreferences
// change: begin - use a stable string key for the drawer selection.
import androidx.datastore.preferences.core.stringPreferencesKey
// change: end
import com.tfcporciuncula.flow.FlowSharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
// change: begin - filter settings updates and read the drawer selection once on launch.
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
// change: end
import kotlinx.coroutines.flow.map
import me.msoul.datastore.EnumPreference
import me.msoul.datastore.getEnum
import me.msoul.datastore.setEnum
import java.io.IOException

class PreferenceRepository(
    val dataStore: DataStore<Preferences>,
    private val sharedPreferences: FlowSharedPreferences
) {
    fun getEncryptedString(key: String): Flow<String> {
        return sharedPreferences.getString(key, "").asFlow()
    }

    fun getAll(): Flow<AppPreferences> {
        return dataStore.data
            .catch {
                if (it is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw it
                }
            }
            .map { prefs ->
                AppPreferences(
                    layoutMode = prefs.getEnum(),
                    themeMode = prefs.getEnum(),
                    darkThemeMode = prefs.getEnum(),
                    colorScheme = prefs.getEnum(),
                    sortMethod = prefs.getEnum(),
                    sortTagsMethod = prefs.getEnum(),
                    sortNavdrawerNotebooksMethod = prefs.getEnum(),
                    backupStrategy = prefs.getEnum(),
                    noteDeletionTime = prefs.getEnum(),
                    dateFormat = prefs.getEnum(),
                    timeFormat = prefs.getEnum(),
                    openMediaIn = prefs.getEnum(),
                    showDate = prefs.getEnum(),
                    editorFontSize = prefs.getEnum(),
                    showFabChangeMode = prefs.getEnum(),
                    groupNotesWithoutNotebook = prefs.getEnum(),
                    moveCheckedItems = prefs.getEnum(),
                    defaultEditorMode = prefs.getEnum(),
                    cloudService = prefs.getEnum(),
                    syncMode = prefs.getEnum(),
                    backgroundSync = prefs.getEnum(),
                    newNotesSyncable = prefs.getEnum(),
                    trustSelfSignedCertificate = prefs.getEnum(),
                )
            }
            // change: begin - selecting a drawer page does not change AppPreferences.
            .distinctUntilChanged()
            // change: end
    }

    // change: begin - keep the last drawer page separate from user-facing settings.
    suspend fun getLastDrawerSelection(): String? = try {
        dataStore.data.first()[LAST_DRAWER_SELECTION]
    } catch (_: IOException) {
        null
    }

    suspend fun setLastDrawerSelection(selection: String) {
        dataStore.edit { it[LAST_DRAWER_SELECTION] = selection }
    }
    // change: end

    inline fun <reified T> get(): Flow<T> where T : Enum<T>, T : EnumPreference = dataStore.getEnum()

    suspend fun putEncryptedStrings(vararg pairs: Pair<String, String>) {
        pairs.forEach { (key, value) ->
            sharedPreferences.getString(key).setAndCommit(value)
        }
    }

    suspend fun <T> set(preference: T) where T : Enum<T>, T : EnumPreference = dataStore.setEnum(preference)

    companion object {
        // change: begin - preference key for local drawer state.
        private val LAST_DRAWER_SELECTION = stringPreferencesKey("last_drawer_selection")
        // change: end
        const val NEXTCLOUD_INSTANCE_URL = "NEXTCLOUD_INSTANCE_URL"
        const val NEXTCLOUD_USERNAME = "NEXTCLOUD_USERNAME"
        const val NEXTCLOUD_PASSWORD = "NEXTCLOUD_PASSWORD"
        const val STORAGE_LOCATION = "STORAGE_LOCATION"
    }
}
