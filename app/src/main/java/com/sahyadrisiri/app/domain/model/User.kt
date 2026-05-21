package com.sahyadrisiri.app.domain.model

sealed class AuthState {
    object Loading : AuthState()
    object Unauthenticated : AuthState()
    data class Anonymous(val uid: String) : AuthState()
    data class SignedIn(
        val uid: String,
        val displayName: String?,
        val email: String?,
        val photoUrl: String?
    ) : AuthState()
}

data class SahyadriUser(
    val uid: String,
    val displayName: String? = null,
    val email: String? = null,
    val isAnonymous: Boolean = true,
    val village: String? = null,
    val district: String? = null,
    val subscribedStreams: List<String> = emptyList()
)