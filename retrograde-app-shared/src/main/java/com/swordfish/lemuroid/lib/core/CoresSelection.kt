package com.swordfish.lemuroid.lib.core

import android.content.SharedPreferences
import androidx.core.content.edit
import com.fredporciuncula.flow.preferences.FlowSharedPreferences
import com.swordfish.lemuroid.lib.library.CoreID
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.SystemCoreConfig
import com.swordfish.lemuroid.lib.library.SystemID
import com.swordfish.lemuroid.lib.migration.DesmumeMigrationHandler
import com.swordfish.lemuroid.lib.storage.DirectoriesManager
import dagger.Lazy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class CoresSelection(
    private val sharedPreferencesFactory: Lazy<SharedPreferences>,
    private val desmumeMigrationHandler: DesmumeMigrationHandler,
    private val directoriesManager: DirectoriesManager,
) {
    private val sharedPreferences by lazy { sharedPreferencesFactory.get() }

    private val flowSharedPreferences by lazy { FlowSharedPreferences(sharedPreferences) }

    data class SelectedCore(
        val system: GameSystem,
        val coreConfig: SystemCoreConfig,
    )

    fun getSelectedCores(): Flow<List<SelectedCore>> {
        val configurableSystems =
            GameSystem
                .all()
                .filter { it.systemCoreConfigs.size > 1 }

        val configurationFlows =
            configurableSystems.map { system ->
                getSelectedCoreConfigForSystem(system)
                    .map { SelectedCore(system, it) }
            }

        return combine(configurationFlows) { it.toList() }
    }

    suspend fun updateCoreConfigForSystem(
        system: GameSystem,
        coreID: CoreID,
    ) = withContext(Dispatchers.IO) {
        sharedPreferences
            .edit()
            .putString(computeSystemPreferenceKey(system.id), coreID.coreName)
            .commit()
    }

    suspend fun getCoreConfigForSystem(system: GameSystem): SystemCoreConfig =
        getSelectedCoreConfigForSystem(system).first()

    private fun getSelectedCoreConfigForSystem(system: GameSystem): Flow<SystemCoreConfig> =
        getSelectedCoreNameForSystem(system)
            .map { coreName ->
                system.systemCoreConfigs
                    .firstOrNull { it.coreID.coreName == coreName }
                    ?: getDefaultCoreConfigForSystem(system)
            }

    private fun getSelectedCoreNameForSystem(system: GameSystem): Flow<String> =
        flow {
            val preferenceKey = computeSystemPreferenceKey(system.id)
            val currentValue = flowSharedPreferences.sharedPreferences.getString(preferenceKey, null)
            var defaultValue = currentValue

            if (currentValue == null) {
                defaultValue = getDefaultCoreConfigForSystem(system).coreID.coreName
                flowSharedPreferences.sharedPreferences.edit(true) {
                    putString(preferenceKey, defaultValue)
                }
            }

            val preference =
                flowSharedPreferences.getString(
                    preferenceKey,
                    defaultValue,
                )
            emitAll(preference.asFlow())
        }.flowOn(Dispatchers.IO)

    // TODO Also get rid of this when desmume is gone
    private fun getDefaultCoreConfigForSystem(system: GameSystem): SystemCoreConfig {
        return when (system.id) {
            SystemID.NDS -> {
                val coreID =
                    if (desmumeMigrationHandler.hasPendingDesmumeSaves()) {
                        CoreID.DESMUME
                    } else {
                        CoreID.MELONDS
                    }
                system.systemCoreConfigs.first { it.coreID == coreID }
            }
            SystemID.NINTENDO_3DS -> {
                val hasCitraData =
                    listOf(directoriesManager.getSavesDirectory(), directoriesManager.getSystemDirectory())
                        .any { File(it, "Citra").isDirectory }
                val coreID = if (hasCitraData) CoreID.CITRA else CoreID.AZAHAR
                system.systemCoreConfigs.first { it.coreID == coreID }
            }
            else -> system.systemCoreConfigs.first()
        }
    }

    companion object {
        private const val CORE_SELECTION_BINDING_PREFERENCE_BASE_KEY = "pref_key_core_selection"

        fun computeSystemPreferenceKey(systemID: SystemID) =
            "${CORE_SELECTION_BINDING_PREFERENCE_BASE_KEY}_${systemID.dbname}"
    }
}
