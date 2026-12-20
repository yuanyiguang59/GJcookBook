package com.example.gjcookbook.data.auth

import android.content.Context
import com.example.gjcookbook.data.local.UserDao
import com.example.gjcookbook.data.local.UserEntity
import com.example.gjcookbook.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepository(
    context: Context,
    private val userDao: UserDao,
    private val recipes: () -> RecipeRepository,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _session = MutableStateFlow(prefs.getString(KEY_USER, null))
    val session: StateFlow<String?> = _session.asStateFlow()

    fun currentUser(): String? = _session.value

    suspend fun userCount(): Int = userDao.count()

    suspend fun register(username: String, password: String): Result<Unit> {
        val name = username.trim()
        val error = validateCredentials(name, password)
        if (error != null) return Result.failure(IllegalArgumentException(error))
        if (userDao.count() >= MAX_USERS) {
            return Result.failure(IllegalStateException("本机最多两个账号"))
        }
        if (userDao.getByUsername(name) != null) {
            return Result.failure(IllegalStateException("该账号已存在"))
        }
        val salt = PasswordHasher.newSalt()
        userDao.insert(
            UserEntity(
                username = name,
                passwordSalt = salt,
                passwordHash = PasswordHasher.hash(password, salt),
                createdAt = System.currentTimeMillis(),
            ),
        )
        persistSession(name)
        recipes().claimUnownedRecipes(name)
        return Result.success(Unit)
    }

    suspend fun login(username: String, password: String): Result<Unit> {
        val name = username.trim()
        val error = validateCredentials(name, password)
        if (error != null) return Result.failure(IllegalArgumentException(error))
        val user = userDao.getByUsername(name)
            ?: return Result.failure(IllegalArgumentException("账号或密码不正确"))
        if (!PasswordHasher.matches(password, user.passwordSalt, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("账号或密码不正确"))
        }
        persistSession(name)
        recipes().claimUnownedRecipes(name)
        return Result.success(Unit)
    }

    fun logout() {
        persistSession(null)
    }

    private fun persistSession(username: String?) {
        prefs.edit().putString(KEY_USER, username).apply()
        _session.value = username
    }

    companion object {
        const val MAX_USERS = 2
        private const val PREFS = "gjcookbook_auth"
        private const val KEY_USER = "session_user"

        fun validateCredentials(username: String, password: String): String? {
            if (username.length < 2 || username.length > 32) return "账号长度为 2 到 32 个字符"
            if (password.length < 4) return "密码至少 4 位"
            return null
        }
    }
}
