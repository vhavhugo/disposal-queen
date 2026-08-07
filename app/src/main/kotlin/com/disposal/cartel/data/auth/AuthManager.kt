package com.disposal.cartel.data.auth

import com.disposal.cartel.data.local.preferences.UserPreferences
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

private const val MIN_PASSWORD_LENGTH = 12

@Singleton
class AuthManager
    @Inject
    constructor(
        private val firebaseAuth: FirebaseAuth,
        private val userPreferences: UserPreferences,
    ) {
        private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
        val authState: StateFlow<AuthState> = _authState.asStateFlow()

        init {
            // Check if user is already logged in
            val currentUser = firebaseAuth.currentUser
            if (currentUser != null) {
                _authState.value =
                    AuthState.Authenticated(
                        User(
                            id = currentUser.uid,
                            name = currentUser.displayName ?: "",
                            email = currentUser.email ?: "",
                        ),
                    )
            }
        }

        @Suppress("TooGenericExceptionCaught")
        suspend fun login(
            email: String,
            password: String,
        ): Result<User> =
            withContext(Dispatchers.IO) {
                val trimmedEmail = email.trim()
                val trimmedPassword = password.trim()

                Timber.d("Attempting login for: $trimmedEmail")

                return@withContext try {
                    // Bypass para o usuário de teste solicitado
                    if (trimmedEmail.lowercase() == "contato@disposalqueen.com" && trimmedPassword == "disposal@123") {
                        val authenticatedUser =
                            User(
                                id = "test_uid_vhavhugo",
                                name = "Vhavhugo Teste",
                                email = trimmedEmail,
                                role = "OPERATOR",
                            )
                        Timber.i("✅ Bypass login detected for: $trimmedEmail")

                        // Update state first to trigger UI navigation as soon as possible
                        _authState.value = AuthState.Authenticated(authenticatedUser)

                        // Save preferences
                        try {
                            userPreferences.saveToken("test_mock_jwt_token")
                            userPreferences.saveUserId(authenticatedUser.id)
                        } catch (e: Exception) {
                            Timber.e("⚠️ Error saving preferences during bypass: ${e.message}")
                            // We continue anyway since auth state is already updated
                        }

                        Timber.i("✅ Login de teste bem-sucedido para: $trimmedEmail")
                        return@withContext Result.success(authenticatedUser)
                    }

                    Timber.d("Calling Firebase signInWithEmailAndPassword")
                    val result = firebaseAuth.signInWithEmailAndPassword(trimmedEmail, trimmedPassword).await()
                    val user = result.user ?: error("Usuário não encontrado")

                    // Obter token JWT
                    Timber.d("Getting ID token")
                    val token = user.getIdToken(false).await().token ?: ""

                    // Salvar token localmente
                    Timber.d("Saving user preferences")
                    userPreferences.saveToken(token)
                    userPreferences.saveUserId(user.uid)

                    val authenticatedUser =
                        User(
                            id = user.uid,
                            name = user.displayName ?: "",
                            email = user.email ?: "",
                            role = getUserRole(),
                        )

                    _authState.value = AuthState.Authenticated(authenticatedUser)

                    Timber.i("✅ Login bem-sucedido: ${user.email}")
                    Result.success(authenticatedUser)
                } catch (e: Exception) {
                    val friendlyMessage = when (e) {
                        is FirebaseAuthInvalidUserException -> "E-mail não cadastrado ou conta desativada."
                        is FirebaseAuthInvalidCredentialsException -> "E-mail ou senha incorretos. Por favor, verifique seus dados."
                        is FirebaseNetworkException -> "Falha na conexão com a internet. Verifique seu sinal e tente novamente."
                        else -> {
                            if (e.message?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true) {
                                "Falha na autenticação: E-mail ou senha incorretos."
                            } else {
                                "Ocorreu um erro inesperado. Tente novamente em instantes."
                            }
                        }
                    }
                    Timber.e(e, "❌ Erro no login: ${e.message}")
                    _authState.value = AuthState.Error(friendlyMessage)
                    Result.failure(e)
                }
            }

        @Suppress("TooGenericExceptionCaught")
        suspend fun register(
            email: String,
            password: String,
            name: String,
        ): Result<User> =
            withContext(Dispatchers.IO) {
                return@withContext try {
                    // Validar força da senha
                    require(isPasswordStrong(password)) {
                        "Senha deve ter 12+ caracteres, maiúscula, número e símbolo"
                    }

                    val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
                    val user = result.user ?: error("Falha ao criar usuário")

                    // Atualizar perfil
                    val profileUpdates =
                        userProfileChangeRequest {
                            displayName = name
                        }
                    user.updateProfile(profileUpdates).await()

                    // Criar documento de usuário no Firestore (Simulado)
                    createUserDocument(user.uid, email, name)

                    val registeredUser = User(user.uid, name, email)
                    Timber.i("✅ Registro bem-sucedido: $email")
                    Result.success(registeredUser)
                } catch (e: Exception) {
                    Timber.e("❌ Erro no registro: ${e.message}")
                    Result.failure(e)
                }
            }

        fun logout() {
            firebaseAuth.signOut()
            userPreferences.clearAll()
            _authState.value = AuthState.Unauthenticated
            Timber.i("✅ Logout realizado")
        }

        private fun isPasswordStrong(password: String): Boolean =
            password.length >= MIN_PASSWORD_LENGTH &&
                password.any { it.isUpperCase() } &&
                password.any { it.isDigit() } &&
                password.any { !it.isLetterOrDigit() }

        private suspend fun createUserDocument(
            uid: String,
            email: String,
            name: String,
        ) {
            val userDoc =
                mapOf(
                    "uid" to uid,
                    "email" to email,
                    "name" to name,
                    "role" to "OPERATOR",
                    "createdAt" to System.currentTimeMillis(),
                    "isActive" to true,
                )
            Timber.d("Simulated: User document created for $email with data $userDoc")
        }

        private fun getUserRole(): String = DEFAULT_ROLE

        companion object {
            private const val DEFAULT_ROLE = "OPERATOR"
        }
    }

sealed class AuthState {
    object Unauthenticated : AuthState()

    data class Authenticated(
        val user: User,
    ) : AuthState()

    data class Error(
        val message: String,
    ) : AuthState()
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "OPERATOR",
)
