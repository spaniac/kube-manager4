package com.kubemanager.cluster.adapter.out.persistence.adapter;

import com.kubemanager.cluster.application.port.out.EncryptionPort;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Phase 1 placeholder: Base64 encode/decode.
 * Will be replaced with AES encryption in a later phase.
 */
@Component
public class Base64EncryptionAdapter implements EncryptionPort {

    @Override
    public String encrypt(String plainText) {
        return Base64.getEncoder().encodeToString(
                plainText.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String decrypt(String encryptedText) {
        return new String(Base64.getDecoder().decode(encryptedText),
                StandardCharsets.UTF_8);
    }
}
