package com.example.kahvedunyasi.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.kahvedunyasi.data.model.ActionResult
import com.example.kahvedunyasi.data.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

object UserRepository {

    private const val PREFS_NAME = "kahve_users"
    private const val KEY_USERS = "users"
    private const val KEY_CURRENT_USERNAME = "current_username"
    private const val KEY_CURRENT_EMAIL = "current_email"
    private const val KEY_CURRENT_GUEST = "current_guest"
    private const val KEY_GUEST_NOTIFICATIONS = "guest_notifications"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun isLoggedIn(): Boolean {
        ensureInitialized()
        return !prefs.getString(KEY_CURRENT_USERNAME, null).isNullOrBlank()
    }

    fun login(username: String, password: String): ActionResult {
        ensureInitialized()
        val user = getStoredUsers().find { it.username == username && it.password == password }
            ?: return ActionResult(false, "Kullanici adi veya sifre hatali.")
        setCurrentSession(user.username, user.email, false)
        return ActionResult(true, "Giris basarili.")
    }

    fun registerUser(username: String, email: String, password: String): ActionResult {
        ensureInitialized()
        val users = getStoredUsers().toMutableList()
        if (users.any { it.username.equals(username, ignoreCase = true) }) {
            return ActionResult(false, "Bu kullanici adi zaten kayitli.")
        }
        val newUser = UserProfile(
            username = username,
            email = email,
            password = password,
            notificationsEnabled = true,
            isGuest = false
        )
        users += newUser
        saveUsers(users)
        setCurrentSession(newUser.username, newUser.email, false)
        return ActionResult(true, "Kayit basarili.")
    }

    fun loginAsGuest() {
        ensureInitialized()
        setCurrentSession("Misafir", "guest@kahvedunyasi.app", true)
    }

    fun getCurrentUser(): UserProfile? {
        ensureInitialized()
        val username = prefs.getString(KEY_CURRENT_USERNAME, null) ?: return null
        val email = prefs.getString(KEY_CURRENT_EMAIL, "") ?: ""
        val isGuest = prefs.getBoolean(KEY_CURRENT_GUEST, false)
        return if (isGuest) {
            UserProfile(
                username = username,
                email = email,
                password = "",
                notificationsEnabled = prefs.getBoolean(KEY_GUEST_NOTIFICATIONS, true),
                isGuest = true
            )
        } else {
            getStoredUsers().find { it.username == username }
        }
    }

    fun updateProfile(newUsername: String, newEmail: String): ActionResult {
        ensureInitialized()
        val currentUser = getCurrentUser() ?: return ActionResult(false, "Aktif kullanici bulunamadi.")
        if (currentUser.isGuest) {
            setCurrentSession(newUsername, newEmail, true)
            return ActionResult(true, "Misafir profil guncellendi.")
        }

        val users = getStoredUsers().toMutableList()
        if (users.any { it.username.equals(newUsername, ignoreCase = true) && it.username != currentUser.username }) {
            return ActionResult(false, "Bu kullanici adi zaten kullanimda.")
        }

        val index = users.indexOfFirst { it.username == currentUser.username }
        if (index == -1) return ActionResult(false, "Profil guncellenemedi.")

        val updatedUser = users[index].copy(username = newUsername, email = newEmail)
        users[index] = updatedUser
        saveUsers(users)
        setCurrentSession(updatedUser.username, updatedUser.email, false)
        return ActionResult(true, "Profil guncellendi.")
    }

    fun changePassword(currentPassword: String, newPassword: String): ActionResult {
        ensureInitialized()
        val currentUser = getCurrentUser() ?: return ActionResult(false, "Aktif kullanici bulunamadi.")
        if (currentUser.isGuest) {
            return ActionResult(false, "Misafir hesapta sifre degistirme yok.")
        }
        if (currentUser.password != currentPassword) {
            return ActionResult(false, "Mevcut sifre hatali.")
        }

        val users = getStoredUsers().toMutableList()
        val index = users.indexOfFirst { it.username == currentUser.username }
        if (index == -1) return ActionResult(false, "Sifre guncellenemedi.")

        users[index] = users[index].copy(password = newPassword)
        saveUsers(users)
        return ActionResult(true, "Sifre guncellendi.")
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        ensureInitialized()
        val currentUser = getCurrentUser() ?: return
        if (currentUser.isGuest) {
            prefs.edit().putBoolean(KEY_GUEST_NOTIFICATIONS, enabled).apply()
            return
        }

        val users = getStoredUsers().toMutableList()
        val index = users.indexOfFirst { it.username == currentUser.username }
        if (index == -1) return

        users[index] = users[index].copy(notificationsEnabled = enabled)
        saveUsers(users)
    }

    fun logout() {
        ensureInitialized()
        prefs.edit()
            .remove(KEY_CURRENT_USERNAME)
            .remove(KEY_CURRENT_EMAIL)
            .putBoolean(KEY_CURRENT_GUEST, false)
            .apply()
    }

    private fun setCurrentSession(username: String, email: String, isGuest: Boolean) {
        prefs.edit()
            .putString(KEY_CURRENT_USERNAME, username)
            .putString(KEY_CURRENT_EMAIL, email)
            .putBoolean(KEY_CURRENT_GUEST, isGuest)
            .apply()
    }

    private fun getStoredUsers(): List<UserProfile> {
        val usersJson = prefs.getString(KEY_USERS, "[]").orEmpty()
        val usersArray = JSONArray(usersJson)
        val users = mutableListOf<UserProfile>()
        for (index in 0 until usersArray.length()) {
            val userJson = usersArray.getJSONObject(index)
            users += UserProfile(
                username = userJson.getString("username"),
                email = userJson.getString("email"),
                password = userJson.getString("password"),
                notificationsEnabled = userJson.optBoolean("notificationsEnabled", true),
                isGuest = false
            )
        }
        return users
    }

    private fun saveUsers(users: List<UserProfile>) {
        val usersArray = JSONArray()
        users.forEach { user ->
            usersArray.put(
                JSONObject()
                    .put("username", user.username)
                    .put("email", user.email)
                    .put("password", user.password)
                    .put("notificationsEnabled", user.notificationsEnabled)
            )
        }
        prefs.edit().putString(KEY_USERS, usersArray.toString()).apply()
    }

    private fun ensureInitialized() {
        check(::prefs.isInitialized) { "UserRepository must be initialized before use." }
    }
}
