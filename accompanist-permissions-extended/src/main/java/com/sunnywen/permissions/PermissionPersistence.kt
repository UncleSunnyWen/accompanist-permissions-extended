/*
 * Copyright 2025 Sunny Wen
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.sunnywen.permissions

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
internal object PermissionPersistence {

    private const val PREFS_NAME = "permission_prefs" // SharedPreferences file name
    private const val KEY_DENIED_PREFIX = "was_denied_once_" // Prefix for all permission denial keys

    // In-memory cache for denied permissions status
    private val deniedPermissionsCache = mutableMapOf<String, Boolean>()

    /**
     * Returns the SharedPreferences instance for storing permission denial flags.
     */
    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Builds the SharedPreferences key for the given [permission].
     */
    private fun deniedKey(permission: String): String = "$KEY_DENIED_PREFIX$permission"

    /**
     * Marks the given [permission] as denied at least once, and updates the in-memory cache.
     */
    fun markDeniedOnce(context: Context, permission: String) {
        deniedPermissionsCache[permission] = true // Cache the denial status
        prefs(context).edit {
            putBoolean(deniedKey(permission), true) // Use the KTX edit function to modify SharedPreferences
        }
    }

    /**
     * Clears the previously stored denial flag for the given [permission], and updates the in-memory cache.
     */
    fun clearDeniedFlag(context: Context, permission: String) {
        deniedPermissionsCache[permission] = false // Update the cache
        prefs(context).edit {
            remove(deniedKey(permission)) // Use KTX to remove the key from SharedPreferences
        }
    }

    /**
     * Returns whether the given [permission] was denied at least once, checking the in-memory cache first.
     */
    fun wasDeniedBefore(context: Context, permission: String): Boolean {
        // First check the in-memory cache for the denied status
        deniedPermissionsCache[permission]?.let { return it }

        // If not found in the cache, read from SharedPreferences
        val deniedStatus = prefs(context).getBoolean(deniedKey(permission), false)
        deniedPermissionsCache[permission] = deniedStatus // Update the cache with the value from SharedPreferences
        return deniedStatus
    }
}
