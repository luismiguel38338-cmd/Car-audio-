package com.caraudiodsp.data

import com.caraudiodsp.model.AbSlot
import com.caraudiodsp.model.BassMode
import com.caraudiodsp.model.CustomSoundProfile
import com.caraudiodsp.model.DspAbSnapshot
import com.caraudiodsp.model.DspSettings
import com.caraudiodsp.model.EqualizerSettings
import com.caraudiodsp.model.OutputKind
import com.caraudiodsp.model.SplWeighting
import org.json.JSONObject

data class DspBackupPayload(
    val appVersion: String,
    val exportedAtMs: Long,
    val dspSettings: DspSettings,
    val equalizerSettings: EqualizerSettings,
    val bassMode: BassMode,
    val customProfiles: List<CustomSoundProfile>,
    val abSlotA: DspAbSnapshot?,
    val abSlotB: DspAbSnapshot?,
    val outputProfiles: Map<OutputKind, Pair<DspSettings, EqualizerSettings>>,
    val keepScreenOn: Boolean,
    val liteVisuals: Boolean,
    val autoProfileByOutput: Boolean,
    val splWeighting: SplWeighting
)

/**
 * Serialización y restauración segura en formato JSON para respaldar o migrar
 * toda la configuración DSP del dispositivo sin servidores externos.
 */
object DspBackupRepository {
    private const val BACKUP_SCHEMA = "car_audio_dsp_pro_backup"
    private const val BACKUP_VERSION = 1

    fun exportBackupJson(
        localStore: LocalPreferencesStore,
        appVersion: String = "6.7.0",
        liteVisualsDefault: Boolean = false
    ): String {
        val outputObj = JSONObject()
        OutputKind.entries.forEach { kind ->
            localStore.loadOutputKindProfile(kind)?.let { (dsp, eq) ->
                outputObj.put(
                    kind.name,
                    JSONObject().apply {
                        put("dsp", LocalPreferencesStore.dspToJson(dsp))
                        put("eq", LocalPreferencesStore.eqToJson(eq))
                    }
                )
            }
        }

        val root = JSONObject().apply {
            put("schema", BACKUP_SCHEMA)
            put("version", BACKUP_VERSION)
            put("appVersion", appVersion)
            put("exportedAtMs", System.currentTimeMillis())
            put("dspSettings", LocalPreferencesStore.dspToJson(localStore.loadDspSettings()))
            put("equalizerSettings", LocalPreferencesStore.eqToJson(localStore.loadEqualizerSettings()))
            put("bassMode", localStore.loadBassMode().name)
            put("customProfiles", LocalPreferencesStore.profilesToJsonArray(localStore.loadCustomSoundProfiles()))
            localStore.loadAbSnapshot(AbSlot.A)?.let { put("abSlotA", LocalPreferencesStore.abSnapshotToJson(it)) }
            localStore.loadAbSnapshot(AbSlot.B)?.let { put("abSlotB", LocalPreferencesStore.abSnapshotToJson(it)) }
            put("outputProfiles", outputObj)
            put("settings", JSONObject().apply {
                put("keepScreenOn", localStore.keepScreenOn)
                put("liteVisuals", localStore.getLiteVisualsEnabled(liteVisualsDefault))
                put("autoProfileByOutput", localStore.autoProfileByOutput)
                put("splWeighting", localStore.loadSplWeighting().name)
            })
        }
        return root.toString(2)
    }

    fun parseBackupJson(rawJson: String): Result<DspBackupPayload> {
        return runCatching {
            val trimmed = rawJson.trim()
            require(trimmed.isNotEmpty()) { "El archivo JSON está vacío." }
            val root = JSONObject(trimmed)
            val schema = root.optString("schema", "")
            require(schema == BACKUP_SCHEMA) {
                "El archivo no corresponde a un respaldo de Car Audio DSP Pro."
            }
            val dspObj = root.optJSONObject("dspSettings")
                ?: throw IllegalArgumentException("Falta el bloque dspSettings en el respaldo.")
            val eqObj = root.optJSONObject("equalizerSettings")
                ?: throw IllegalArgumentException("Falta el bloque equalizerSettings en el respaldo.")

            val dspSettings = LocalPreferencesStore.dspFromJson(dspObj)
            val eqSettings = LocalPreferencesStore.eqFromJson(eqObj)
            val bassMode = runCatching {
                BassMode.valueOf(root.optString("bassMode", BassMode.NORMAL.name))
            }.getOrDefault(BassMode.NORMAL)

            val profilesArr = root.optJSONArray("customProfiles")
            val customProfiles = if (profilesArr != null) {
                LocalPreferencesStore.profilesFromJsonArray(profilesArr)
            } else emptyList()

            val abSlotA = root.optJSONObject("abSlotA")?.let {
                LocalPreferencesStore.abSnapshotFromJson(AbSlot.A, it)
            }
            val abSlotB = root.optJSONObject("abSlotB")?.let {
                LocalPreferencesStore.abSnapshotFromJson(AbSlot.B, it)
            }

            val outputMap = LinkedHashMap<OutputKind, Pair<DspSettings, EqualizerSettings>>()
            val outputObj = root.optJSONObject("outputProfiles")
            if (outputObj != null) {
                OutputKind.entries.forEach { kind ->
                    val entry = outputObj.optJSONObject(kind.name)
                    if (entry != null) {
                        val oDsp = LocalPreferencesStore.dspFromJson(entry.optJSONObject("dsp") ?: JSONObject())
                        val oEq = LocalPreferencesStore.eqFromJson(entry.optJSONObject("eq") ?: JSONObject())
                        outputMap[kind] = oDsp to oEq
                    }
                }
            }

            val settingsObj = root.optJSONObject("settings") ?: JSONObject()
            val splWeighting = runCatching {
                SplWeighting.valueOf(settingsObj.optString("splWeighting", SplWeighting.C_WEIGHTING.name))
            }.getOrDefault(SplWeighting.C_WEIGHTING)

            DspBackupPayload(
                appVersion = root.optString("appVersion", "6.7.0"),
                exportedAtMs = root.optLong("exportedAtMs", System.currentTimeMillis()),
                dspSettings = dspSettings,
                equalizerSettings = eqSettings,
                bassMode = bassMode,
                customProfiles = customProfiles,
                abSlotA = abSlotA,
                abSlotB = abSlotB,
                outputProfiles = outputMap,
                keepScreenOn = settingsObj.optBoolean("keepScreenOn", false),
                liteVisuals = settingsObj.optBoolean("liteVisuals", false),
                autoProfileByOutput = settingsObj.optBoolean("autoProfileByOutput", true),
                splWeighting = splWeighting
            )
        }
    }

    fun applyBackup(localStore: LocalPreferencesStore, payload: DspBackupPayload) {
        localStore.saveDspSettings(payload.dspSettings)
        localStore.saveEqualizerSettings(payload.equalizerSettings)
        localStore.saveBassMode(payload.bassMode)
        localStore.saveCustomSoundProfiles(payload.customProfiles)
        localStore.saveAbSnapshot(AbSlot.A, payload.abSlotA)
        localStore.saveAbSnapshot(AbSlot.B, payload.abSlotB)
        OutputKind.entries.forEach { kind ->
            val prof = payload.outputProfiles[kind]
            if (prof != null) localStore.saveOutputKindProfile(kind, prof.first, prof.second)
            else localStore.clearOutputKindProfile(kind)
        }
        localStore.keepScreenOn = payload.keepScreenOn
        localStore.setLiteVisualsEnabled(payload.liteVisuals)
        localStore.autoProfileByOutput = payload.autoProfileByOutput
        localStore.saveSplWeighting(payload.splWeighting)
    }
}
