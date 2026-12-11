package com.ritwikg.messageinajar.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/** The v1.9 Preferences DataStore. Only [LegacyMigration] should touch it. */
internal val Context.legacyStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
