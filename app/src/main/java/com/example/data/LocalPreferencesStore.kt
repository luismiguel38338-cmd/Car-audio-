package com.example.data

import android.content.Context
import com.example.model.AbSlot
import com.example.model.BassMode
import com.example.model.CarAudioThemeType
import com.example.model.CustomSoundProfile
import com.example.model.DspAbSnapshot
import com.example.model.DspSettings
import com.example.model.EqPresetCatalog
import com.example.model.EqPresetItem
import com.example.model.EqualizerSettings
import com.example.model.OutputKind
import com.example.model.SplWeighting
import org.json.JSONArray
import org.json.JSONObject

/**
 * Almacenamiento local de preferencias, DSP, ecualizador, snapshots A/B y perfiles por salida.
 */
class LocalPreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences("car_audio_dsp_prefs", Context.MODE_PRIVATE)

    var keepScreenOn: Boolean
        get() = prefs.getBoolean("keep_screen_on", false)
        set(value) = prefs.edit().putBoolean("keep_screen_on", value).apply()

    var autoProfileByOutput: Boolean
        get() = prefs.getBoolean("auto_profile_by_output", true)
        set(value) = prefs.edit().putBoolean("auto_profile_by_output", value).apply()

    fun loadSplWeighting(): SplWeighting {
        val raw = prefs.getString("spl_weighting", SplWeighting.C_WEIGHTING.name)
        return try {
            SplWeighting.valueOf(raw ?: SplWeighting.C_WEIGHTING.name)
        } catch (_: Throwable) {
            SplWeighting.C_WEIGHTING
        }
    }

    fun saveSplWeighting(weighting: SplWeighting) {
        prefs.edit().putString("spl_weighting", weighting.name).apply()
    }

    fun getLiteVisualsEnabled(defaultLowRam: Boolean): Boolean =
        prefs.getBoolean("lite_visuals_enabled", defaultLowRam)

    fun setLiteVisualsEnabled(value: Boolean) =
        prefs.edit().putBoolean("lite_visuals_enabled", value).apply()

    fun loadTheme(): CarAudioThemeType = CarAudioThemeType.NEON_DSP_PRO

    fun loadBassMode(): BassMode {
        val raw = prefs.getString("bass_mode", BassMode.NORMAL.name)
        return try {
            BassMode.valueOf(raw ?: BassMode.NORMAL.name)
        } catch (_: Throwable) {
            BassMode.NORMAL
        }
    }

    fun saveBassMode(mode: BassMode) {
        prefs.edit().putString("bass_mode", mode.name).apply()
    }

    fun loadDspSettings(): DspSettings {
        val raw = prefs.getString("saved_dsp_json", null) ?: return DspSettings()
        return try {
            dspFromJson(JSONObject(raw))
        } catch (_: Throwable) {
            DspSettings()
        }
    }

    fun saveDspSettings(dsp: DspSettings) {
        try {
            prefs.edit().putString("saved_dsp_json", dspToJson(dsp).toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadEqualizerSettings(): EqualizerSettings {
        val raw = prefs.getString("saved_eq_json", null) ?: return EqualizerSettings()
        return try {
            eqFromJson(JSONObject(raw))
        } catch (_: Throwable) {
            EqualizerSettings()
        }
    }

    fun saveEqualizerSettings(eq: EqualizerSettings) {
        try {
            prefs.edit().putString("saved_eq_json", eqToJson(eq).toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadCustomSoundProfiles(): List<CustomSoundProfile> {
        val raw = prefs.getString("saved_sound_profiles_json", null) ?: return emptyList()
        return try {
            profilesFromJsonArray(JSONArray(raw))
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun saveCustomSoundProfiles(list: List<CustomSoundProfile>) {
        try {
            prefs.edit().putString("saved_sound_profiles_json", profilesToJsonArray(list).toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadPresetsCatalog(): List<EqPresetItem> {
        val raw = prefs.getString("saved_custom_presets", null) ?: return EqPresetCatalog.presets
        return try {
            val arr = JSONArray(raw)
            val customList = List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val bArr = obj.optJSONArray("bands")
                val b31Arr = obj.optJSONArray("bands31")
                val b10Arr = obj.optJSONArray("bands10")
                val b31 = if (b31Arr != null && b31Arr.length() == 31) List(31) { b31Arr.optDouble(it, 0.0).toFloat() } else emptyList()
                val b10 = if (b10Arr != null && b10Arr.length() == 10) {
                    List(10) { b10Arr.optDouble(it, 0.0).toFloat() }
                } else if (b31.size == 31) {
                    EqualizerSettings.bands10From31(b31)
                } else List(10) { 0f }
                EqPresetItem(
                    name = obj.getString("name"),
                    description = obj.optString("desc", "Preset personalizado"),
                    bands10 = b10,
                    bands = if (bArr != null) List(bArr.length()) { bArr.optDouble(it, 0.0).toFloat() } else List(15) { 0f },
                    bands31 = b31,
                    isCustom = true
                )
            }
            EqPresetCatalog.presets + customList
        } catch (_: Throwable) {
            EqPresetCatalog.presets
        }
    }

    fun saveCustomPresets(allPresets: List<EqPresetItem>) {
        try {
            val customOnly = allPresets.filter { it.isCustom && it.name != "Personalizado" && it.name != "Custom" }
            val arr = JSONArray()
            customOnly.forEach { p ->
                arr.put(
                    JSONObject().apply {
                        put("name", p.name)
                        put("desc", p.description)
                        put("bands10", JSONArray(p.bands10.map { it.toDouble() }))
                        put("bands", JSONArray(p.bands.map { it.toDouble() }))
                        put("bands31", JSONArray(p.bands31.map { it.toDouble() }))
                    }
                )
            }
            prefs.edit().putString("saved_custom_presets", arr.toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadAbSnapshot(slot: AbSlot): DspAbSnapshot? {
        val raw = prefs.getString("ab_snapshot_${slot.name}", null) ?: return null
        return try {
            abSnapshotFromJson(slot, JSONObject(raw))
        } catch (_: Throwable) {
            null
        }
    }

    fun saveAbSnapshot(slot: AbSlot, snapshot: DspAbSnapshot?) {
        try {
            val key = "ab_snapshot_${slot.name}"
            if (snapshot == null) {
                prefs.edit().remove(key).apply()
                return
            }
            prefs.edit().putString(key, abSnapshotToJson(snapshot).toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadActiveAbSlot(): AbSlot? {
        val raw = prefs.getString("active_ab_slot", null) ?: return null
        return try {
            AbSlot.valueOf(raw)
        } catch (_: Throwable) {
            null
        }
    }

    fun saveActiveAbSlot(slot: AbSlot?) {
        if (slot == null) prefs.edit().remove("active_ab_slot").apply()
        else prefs.edit().putString("active_ab_slot", slot.name).apply()
    }

    fun saveOutputKindProfile(kind: OutputKind, dsp: DspSettings, eq: EqualizerSettings) {
        try {
            val obj = JSONObject().apply {
                put("dsp", dspToJson(dsp))
                put("eq", eqToJson(eq))
            }
            prefs.edit().putString("output_profile_${kind.name}", obj.toString()).apply()
        } catch (_: Throwable) {}
    }

    fun loadOutputKindProfile(kind: OutputKind): Pair<DspSettings, EqualizerSettings>? {
        val raw = prefs.getString("output_profile_${kind.name}", null) ?: return null
        return try {
            val o = JSONObject(raw)
            val dsp = dspFromJson(o.optJSONObject("dsp") ?: JSONObject())
            val eqObj = o.optJSONObject("eq")
            val eq = if (eqObj != null) eqFromJson(eqObj) else eqFromJson(o)
            dsp to eq
        } catch (_: Throwable) {
            null
        }
    }

    fun clearOutputKindProfile(kind: OutputKind) {
        prefs.edit().remove("output_profile_${kind.name}").apply()
    }

    fun loadSavedOutputProfileKinds(): Set<OutputKind> =
        OutputKind.entries.filter { prefs.contains("output_profile_${it.name}") }.toSet()

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        fun dspFromJson(o: JSONObject): DspSettings {
            return DspSettings(
                dspMasterEnabled = o.optBoolean("master", true),
                preampDb = o.optDouble("preamp", 0.0).toFloat().coerceIn(-12f, 18f),
                bassGainDb = o.optDouble("bass", 1.5).toFloat().coerceIn(-18f, 18f),
                midGainDb = o.optDouble("mid", 0.0).toFloat().coerceIn(-18f, 18f),
                trebleGainDb = o.optDouble("treble", 1.0).toFloat().coerceIn(-18f, 18f),
                masterGainDb = o.optDouble("masterGain", 0.0).toFloat().coerceIn(-18f, 18f),
                bassBoostEnabled = o.optBoolean("bbEn", true),
                bassBoostDb = o.optDouble("bbDb", 3.0).toFloat().coerceIn(0f, 24f),
                bassBoostFreqHz = o.optDouble("bbHz", 48.0).toFloat().coerceIn(30f, 100f),
                subBassEnabled = o.optBoolean("subEn", false),
                subBassBoostDb = o.optDouble("subDb", 3.0).toFloat().coerceIn(0f, 18f),
                subBassFreqHz = o.optDouble("subHz", 35.0).toFloat().coerceIn(20f, 85f),
                subsonicEnabled = o.optBoolean("subsonicEn", o.optBoolean("subsonicAct", false)),
                subsonicFilterActive = o.optBoolean("subsonicAct", false),
                subsonicFrequencyHz = o.optDouble("subsonicHz", 26.0).toFloat().coerceIn(15f, 50f),
                bassPunchLevel = o.optDouble("punch", 0.0).toFloat().coerceIn(0f, 10f),
                loudnessEnabled = o.optBoolean("loudEn", false),
                loudnessGainDb = o.optDouble("loudDb", 3.5).toFloat().coerceIn(0f, 15f),
                stereoWidthPercent = o.optDouble("stereo", 100.0).toFloat().coerceIn(0f, 200f),
                balancePan = o.optDouble("pan", 0.0).toFloat().coerceIn(-1f, 1f),
                compressorEnabled = o.optBoolean("comp", false),
                compressorThresholdDb = o.optDouble("compTh", -12.0).toFloat().coerceIn(-48f, 0f),
                compressorRatio = o.optDouble("compRat", 4.0).toFloat().coerceIn(1f, 20f),
                compressorAttackMs = o.optDouble("compAtt", 10.0).toFloat().coerceIn(1f, 100f),
                compressorReleaseMs = o.optDouble("compRel", 100.0).toFloat().coerceIn(15f, 1000f),
                limiterEnabled = o.optBoolean("lim", true),
                limiterCeilingDb = o.optDouble("limCeil", -0.5).toFloat().coerceIn(-24f, -0.2f),
                hpfEnabled = o.optBoolean("hpfEn", true),
                hpfFrequencyHz = o.optDouble("hpfHz", 24.0).toFloat().coerceIn(15f, 500f),
                hpfSlopeDb = o.optInt("hpfSlope", 24).coerceIn(6, 48),
                hpfQ = o.optDouble("hpfQ", 0.707).toFloat().coerceIn(0.5f, 2.0f),
                lpfEnabled = o.optBoolean("lpfEn", false),
                lpfFrequencyHz = o.optDouble("lpfHz", 19000.0).toFloat().coerceIn(50f, 20000f),
                lpfSlopeDb = o.optInt("lpfSlope", 24).coerceIn(6, 48),
                lpfQ = o.optDouble("lpfQ", 0.707).toFloat().coerceIn(0.5f, 2.0f),
                hiResQualityEnabled = o.optBoolean("hiRes", false),
                tubeWarmthLevel = o.optDouble("tube", 0.0).toFloat().coerceIn(0f, 10f),
                presenceEnabled = o.optBoolean("presEn", false),
                presenceLevel = o.optDouble("presLvl", 2.0).toFloat().coerceIn(0f, 10f),
                clarityEnabled = o.optBoolean("clarEn", false),
                clarityLevel = o.optDouble("clarLvl", 2.5).toFloat().coerceIn(0f, 10f),
                exciterEnabled = o.optBoolean("excEn", false),
                exciterLevel = o.optDouble("excLvl", 3.0).toFloat().coerceIn(0f, 10f),
                activePresetName = o.optString("activePreset", "Estudio Equilibrado")
            )
        }

        fun dspToJson(dsp: DspSettings): JSONObject {
            return JSONObject().apply {
                put("master", dsp.dspMasterEnabled)
                put("preamp", dsp.preampDb.toDouble())
                put("bass", dsp.bassGainDb.toDouble())
                put("mid", dsp.midGainDb.toDouble())
                put("treble", dsp.trebleGainDb.toDouble())
                put("masterGain", dsp.masterGainDb.toDouble())
                put("bbEn", dsp.bassBoostEnabled)
                put("bbDb", dsp.bassBoostDb.toDouble())
                put("bbHz", dsp.bassBoostFreqHz.toDouble())
                put("subEn", dsp.subBassEnabled)
                put("subDb", dsp.subBassBoostDb.toDouble())
                put("subHz", dsp.subBassFreqHz.toDouble())
                put("subsonicEn", dsp.subsonicEnabled)
                put("subsonicAct", dsp.subsonicFilterActive)
                put("subsonicHz", dsp.subsonicFrequencyHz.toDouble())
                put("punch", dsp.bassPunchLevel.toDouble())
                put("loudEn", dsp.loudnessEnabled)
                put("loudDb", dsp.loudnessGainDb.toDouble())
                put("stereo", dsp.stereoWidthPercent.toDouble())
                put("pan", dsp.balancePan.toDouble())
                put("comp", dsp.compressorEnabled)
                put("compTh", dsp.compressorThresholdDb.toDouble())
                put("compRat", dsp.compressorRatio.toDouble())
                put("compAtt", dsp.compressorAttackMs.toDouble())
                put("compRel", dsp.compressorReleaseMs.toDouble())
                put("lim", dsp.limiterEnabled)
                put("limCeil", dsp.limiterCeilingDb.toDouble())
                put("hpfEn", dsp.hpfEnabled)
                put("hpfHz", dsp.hpfFrequencyHz.toDouble())
                put("hpfSlope", dsp.hpfSlopeDb)
                put("hpfQ", dsp.hpfQ.toDouble())
                put("lpfEn", dsp.lpfEnabled)
                put("lpfHz", dsp.lpfFrequencyHz.toDouble())
                put("lpfSlope", dsp.lpfSlopeDb)
                put("lpfQ", dsp.lpfQ.toDouble())
                put("hiRes", dsp.hiResQualityEnabled)
                put("tube", dsp.tubeWarmthLevel.toDouble())
                put("presEn", dsp.presenceEnabled)
                put("presLvl", dsp.presenceLevel.toDouble())
                put("clarEn", dsp.clarityEnabled)
                put("clarLvl", dsp.clarityLevel.toDouble())
                put("excEn", dsp.exciterEnabled)
                put("excLvl", dsp.exciterLevel.toDouble())
                put("activePreset", dsp.activePresetName)
            }
        }

        fun eqFromJson(o: JSONObject): EqualizerSettings {
            val defaults = EqualizerSettings()
            val arr31 = o.optJSONArray("b31")
            val b31 = if (arr31 != null && arr31.length() == 31) {
                List(31) { arr31.optDouble(it, 0.0).toFloat().coerceIn(-15f, 15f) }
            } else defaults.bands31
            val arr15 = o.optJSONArray("b15")
            val b15 = if (arr15 != null && arr15.length() == 15) {
                List(15) { arr15.optDouble(it, 0.0).toFloat().coerceIn(-15f, 15f) }
            } else defaults.bands15
            val arr10 = o.optJSONArray("b10")
            val b10 = if (arr10 != null && arr10.length() == 10) {
                List(10) { arr10.optDouble(it, 0.0).toFloat().coerceIn(-15f, 15f) }
            } else EqualizerSettings.bands10From31(b31)
            val paramArr = o.optJSONArray("paramBands")
            val paramBands = if (paramArr != null && paramArr.length() > 0) {
                List(paramArr.length()) { idx ->
                    val pObj = paramArr.getJSONObject(idx)
                    val typeName = pObj.optString("type", com.example.model.ParametricFilterType.PEAKING.name)
                    val fType = try {
                        com.example.model.ParametricFilterType.valueOf(typeName)
                    } catch (_: Throwable) {
                        com.example.model.ParametricFilterType.PEAKING
                    }
                    com.example.model.ParametricBand(
                        id = pObj.optInt("id", idx + 1),
                        enabled = pObj.optBoolean("en", true),
                        freqHz = pObj.optDouble("f", 1000.0).toFloat().coerceIn(20f, 18000f),
                        gainDb = pObj.optDouble("g", 0.0).toFloat().coerceIn(-15f, 15f),
                        q = pObj.optDouble("q", 1.4).toFloat().coerceIn(0.4f, 8.0f),
                        filterType = fType
                    )
                }
            } else defaults.parametricBands
            return EqualizerSettings(
                isEnabled = o.optBoolean("en", true),
                masterGainDb = o.optDouble("mg", 0.0).toFloat().coerceIn(-12f, 12f),
                bands10 = b10,
                bands31 = b31,
                bands15 = b15,
                parametricBands = paramBands,
                activePresetName = o.optString("preset", "Estudio Equilibrado")
            )
        }

        fun eqToJson(eq: EqualizerSettings): JSONObject {
            return JSONObject().apply {
                put("en", eq.isEnabled)
                put("mg", eq.masterGainDb.toDouble())
                put("preset", eq.activePresetName)
                put("b10", JSONArray(eq.bands10.map { it.toDouble() }))
                put("b15", JSONArray(eq.bands15.map { it.toDouble() }))
                put("b31", JSONArray(eq.bands31.map { it.toDouble() }))
                val pArr = JSONArray()
                eq.parametricBands.forEach { pb ->
                    pArr.put(
                        JSONObject().apply {
                            put("id", pb.id)
                            put("en", pb.enabled)
                            put("f", pb.freqHz.toDouble())
                            put("g", pb.gainDb.toDouble())
                            put("q", pb.q.toDouble())
                            put("type", pb.filterType.name)
                        }
                    )
                }
                put("paramBands", pArr)
            }
        }

        fun profilesFromJsonArray(arr: JSONArray): List<CustomSoundProfile> {
            return List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val b10Arr = obj.optJSONArray("b10")
                val b15Arr = obj.optJSONArray("b15")
                val b31Arr = obj.optJSONArray("b31")
                val dspObj = obj.optJSONObject("dsp") ?: JSONObject()
                val b31 = if (b31Arr != null && b31Arr.length() == 31) {
                    List(31) { b31Arr.optDouble(it, 0.0).toFloat().coerceIn(-15f, 15f) }
                } else List(31) { 0f }
                val b10 = if (b10Arr != null && b10Arr.length() == 10) {
                    List(10) { b10Arr.optDouble(it, 0.0).toFloat().coerceIn(-15f, 15f) }
                } else EqualizerSettings.bands10From31(b31)
                CustomSoundProfile(
                    id = obj.optString("id", "prof_$i"),
                    name = obj.optString("name", "Perfil ${i + 1}"),
                    description = obj.optString("desc", ""),
                    createdAtMs = obj.optLong("createdAt", System.currentTimeMillis()),
                    dspSettings = dspFromJson(dspObj),
                    eqBands10 = b10,
                    eqBands15 = if (b15Arr != null && b15Arr.length() == 15) {
                        List(15) { b15Arr.optDouble(it, 0.0).toFloat().coerceIn(-15f, 15f) }
                    } else List(15) { 0f },
                    eqBands31 = b31
                )
            }
        }

        fun profilesToJsonArray(list: List<CustomSoundProfile>): JSONArray {
            val arr = JSONArray()
            list.forEach { p ->
                arr.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("desc", p.description)
                        put("createdAt", p.createdAtMs)
                        put("dsp", dspToJson(p.dspSettings))
                        put("b10", JSONArray(p.eqBands10.map { it.toDouble() }))
                        put("b15", JSONArray(p.eqBands15.map { it.toDouble() }))
                        put("b31", JSONArray(p.eqBands31.map { it.toDouble() }))
                    }
                )
            }
            return arr
        }

        fun abSnapshotToJson(snapshot: DspAbSnapshot): JSONObject {
            return JSONObject().apply {
                put("name", snapshot.name)
                put("savedAt", snapshot.savedAtMs)
                put("dsp", dspToJson(snapshot.dspSettings))
                put("b10", JSONArray(snapshot.bands10.map { it.toDouble() }))
                put("b31", JSONArray(snapshot.bands31.map { it.toDouble() }))
            }
        }

        fun abSnapshotFromJson(slot: AbSlot, obj: JSONObject): DspAbSnapshot {
            val b10Arr = obj.optJSONArray("b10")
            val b31Arr = obj.optJSONArray("b31")
            val b31 = if (b31Arr != null && b31Arr.length() == 31) {
                List(31) { b31Arr.optDouble(it, 0.0).toFloat().coerceIn(-15f, 15f) }
            } else List(31) { 0f }
            val b10 = if (b10Arr != null && b10Arr.length() == 10) {
                List(10) { b10Arr.optDouble(it, 0.0).toFloat().coerceIn(-15f, 15f) }
            } else EqualizerSettings.bands10From31(b31)
            return DspAbSnapshot(
                slot = slot,
                name = obj.optString("name", slot.label),
                dspSettings = dspFromJson(obj.optJSONObject("dsp") ?: JSONObject()),
                bands10 = b10,
                bands31 = b31,
                savedAtMs = obj.optLong("savedAt", System.currentTimeMillis())
            )
        }
    }
}
