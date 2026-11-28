package com.example.model

import androidx.compose.runtime.Immutable

/**
 * Datos visibles del perfil conectado desde la nube.
 * Se mantiene independiente de Firebase/Firebase Auth para evitar acoplar la UI.
 */
@Immutable
data class CloudUserProfile(
    val uid: String = "",
    val email: String? = null,
    val displayName: String? = null,
)
