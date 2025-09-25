package com.smbpics

import android.content.Context
import android.content.SharedPreferences

data class SmbConnectionConfig(
    val serverAddress: String = "",
    val shareName: String = "",
    val username: String = "",
    val password: String = ""
)

class ConnectionSettings(private val context: Context) {
    companion object {
        private const val PREFS_NAME = "smb_connection_prefs"
        private const val KEY_SERVER_ADDRESS = "server_address"
        private const val KEY_SHARE_NAME = "share_name"
        private const val KEY_USERNAME = "username"
        private const val KEY_PASSWORD = "password"
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveConnection(config: SmbConnectionConfig) {
        prefs.edit()
            .putString(KEY_SERVER_ADDRESS, config.serverAddress)
            .putString(KEY_SHARE_NAME, config.shareName)
            .putString(KEY_USERNAME, config.username)
            .putString(KEY_PASSWORD, config.password)
            .apply()
    }

    fun getLastConnection(): SmbConnectionConfig {
        return SmbConnectionConfig(
            serverAddress = prefs.getString(KEY_SERVER_ADDRESS, "") ?: "",
            shareName = prefs.getString(KEY_SHARE_NAME, "") ?: "",
            username = prefs.getString(KEY_USERNAME, "") ?: "",
            password = prefs.getString(KEY_PASSWORD, "") ?: ""
        )
    }

    fun clearConnection() {
        prefs.edit()
            .remove(KEY_SERVER_ADDRESS)
            .remove(KEY_SHARE_NAME)
            .remove(KEY_USERNAME)
            .remove(KEY_PASSWORD)
            .apply()
    }
}