package com.example.approtatex

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object Prefs {
    private const val NAME = "approtatex_prefs"
    private const val KEY_SELECTED = "selected_apps"
    private val gson = Gson()

    fun saveSelected(ctx: Context, apps: List<AppInfo>) {
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_SELECTED, gson.toJson(apps)).apply()
    }

    fun loadSelected(ctx: Context): List<AppInfo> {
        val json = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .getString(KEY_SELECTED, null) ?: return emptyList()
        val type = object : TypeToken<List<AppInfo>>() {}.type
        return try { gson.fromJson(json, type) } catch (_: Exception) { emptyList() }
    }
}