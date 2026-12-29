package com.example.data

import com.example.model.OvpnProfile

object OvpnParser {

    val SAMPLE_OVPN_CONTENT: String = """
        # Absolute OS Reference OpenVPN Profile
        client
        dev tun0
        proto udp
        remote ch-zrh-04.absolute.vpn 1194
        resolv-retry infinite
        nobind
        persist-key
        persist-tun
        remote-cert-tls server
        cipher AES-256-GCM
        data-ciphers AES-256-GCM:CHACHA20-POLY1305
        auth SHA512
        tls-version-min 1.3
        key-direction 1
        verb 3
        <ca>
        -----BEGIN CERTIFICATE-----
        MIIDXTCCAkWgAwIBAgIJALa8N9z1SampleAbsoluteOSCertificate
        -----END CERTIFICATE-----
        </ca>
        <tls-crypt>
        -----BEGIN OpenVPN Static key V1-----
        00112233445566778899aabbccddeeff
        -----END OpenVPN Static key V1-----
        </tls-crypt>
    """.trimIndent()

    fun parse(rawContent: String, fileName: String, isSample: Boolean = false): OvpnProfile {
        val lines = rawContent.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && !it.startsWith(";") }
            .toList()

        var remoteHost = "unresolved.host"
        var remotePort = 1194
        var proto = "UDP"
        var cipher = "AES-256-GCM"
        var auth = "SHA256"
        var dev = "tun0"
        var hasTlsAuth = false
        var hasEmbeddedCa = false
        var directiveCount = 0

        for (line in lines) {
            if (line.startsWith("<")) {
                when {
                    line.equals("<ca>", ignoreCase = true) -> hasEmbeddedCa = true
                    line.equals("<tls-auth>", ignoreCase = true) ||
                        line.equals("<tls-crypt>", ignoreCase = true) -> hasTlsAuth = true
                }
                continue
            }
            if (line.startsWith("-----") || line.matches(Regex("^[0-9a-fA-F]{16,}$"))) {
                continue
            }
            val parts = line.split(Regex("\\s+"))
            if (parts.isEmpty()) continue
            directiveCount++
            when (parts[0].lowercase()) {
                "remote" -> {
                    if (parts.size >= 2) remoteHost = parts[1]
                    if (parts.size >= 3) remotePort = parts[2].toIntOrNull() ?: remotePort
                    if (parts.size >= 4) proto = parts[3].uppercase()
                }
                "port" -> {
                    if (parts.size >= 2) remotePort = parts[1].toIntOrNull() ?: remotePort
                }
                "proto" -> {
                    if (parts.size >= 2) proto = parts[1].uppercase()
                }
                "cipher" -> {
                    if (parts.size >= 2) cipher = parts[1].uppercase()
                }
                "data-ciphers" -> {
                    if (parts.size >= 2 && cipher == "AES-256-GCM") {
                        cipher = parts[1].substringBefore(":").uppercase()
                    }
                }
                "auth" -> {
                    if (parts.size >= 2) auth = parts[1].uppercase()
                }
                "dev" -> {
                    if (parts.size >= 2) dev = parts[1]
                }
                "tls-auth", "tls-crypt" -> {
                    hasTlsAuth = true
                }
                "ca" -> {
                    hasEmbeddedCa = true
                }
            }
        }

        val cleanName = fileName.ifBlank { "imported.ovpn" }
        return OvpnProfile(
            fileName = cleanName,
            remoteHost = remoteHost,
            remotePort = remotePort,
            proto = proto,
            cipher = cipher,
            auth = auth,
            dev = dev,
            hasTlsAuth = hasTlsAuth,
            hasEmbeddedCa = hasEmbeddedCa,
            directiveCount = directiveCount,
            isSample = isSample,
        )
    }
}
