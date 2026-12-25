package com.scoop.app.core.media

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BundledCertificatesTest {
    @Test fun packagedListIsUsableAndExcludesCompromisedRoot() {
        val pem = File("src/main/assets/gallery/runtime.zip").inputStream().let(BundledCertificates::readCertificates)
        val subjects = CertificateFactory.getInstance("X.509").generateCertificates(ByteArrayInputStream(pem))
            .map { (it as X509Certificate).subjectX500Principal.name }
        assertTrue(subjects.size > 100)
        assertTrue(subjects.none { "emSign ECC Root CA - G3" in it })
    }

    @Test fun missingListIsRejected() {
        val zip = ByteArrayOutputStream().also { bytes ->
            ZipOutputStream(bytes).use { it.putNextEntry(ZipEntry("other.txt")) }
        }.toByteArray()
        assertThrows(IllegalStateException::class.java) { BundledCertificates.readCertificates(zip.inputStream()) }
    }
}
