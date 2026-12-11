package com.example.myapplication.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ITERACIONES = 120_000
    private const val BITS = 256

    fun hash(pass: String): String {
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return "${b64(sal)}:${b64(derivar(pass, sal))}"
    }

    fun verificar(pass: String, guardado: String): Boolean {
        val partes = guardado.split(":")
        if (partes.size != 2) return false
        val sal = Base64.decode(partes[0], Base64.NO_WRAP)
        val esperado = Base64.decode(partes[1], Base64.NO_WRAP)
        return MessageDigest.isEqual(derivar(pass, sal), esperado)
    }

    private fun derivar(pass: String, sal: ByteArray): ByteArray =
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(PBEKeySpec(pass.toCharArray(), sal, ITERACIONES, BITS)).encoded

    private fun b64(b: ByteArray) = Base64.encodeToString(b, Base64.NO_WRAP)
}