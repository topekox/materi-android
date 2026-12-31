package id.belajarandroid.absensi

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

private const val NAMA_KUNCI = "kunci-wajah"
private const val PANJANG_IV = 12

/** Mengunci data dengan kunci yang dibuat Android Keystore dan tidak bisa disalin keluar. */
@Singleton
class Brankas @Inject constructor() {
    fun kunci(ciri: FloatArray): ByteArray {
        val isi = ByteBuffer.allocate(ciri.size * Float.SIZE_BYTES)
        ciri.forEach { isi.putFloat(it) }
        val mesin = Cipher.getInstance("AES/GCM/NoPadding")
        mesin.init(Cipher.ENCRYPT_MODE, ambilKunci())
        // IV bukan rahasia, tetapi dibutuhkan lagi saat membuka.
        return mesin.iv + mesin.doFinal(isi.array())
    }

    fun buka(sandi: ByteArray): FloatArray {
        val mesin = Cipher.getInstance("AES/GCM/NoPadding")
        mesin.init(Cipher.DECRYPT_MODE, ambilKunci(), GCMParameterSpec(128, sandi, 0, PANJANG_IV))
        val isi = ByteBuffer.wrap(mesin.doFinal(sandi, PANJANG_IV, sandi.size - PANJANG_IV))
        return FloatArray(isi.remaining() / Float.SIZE_BYTES) { isi.getFloat() }
    }

    private fun ambilKunci(): SecretKey {
        val gudang = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (gudang.getKey(NAMA_KUNCI, null) as SecretKey?)?.let { return it }

        val pembuat = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        pembuat.init(
            KeyGenParameterSpec.Builder(
                NAMA_KUNCI,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return pembuat.generateKey()
    }
}
