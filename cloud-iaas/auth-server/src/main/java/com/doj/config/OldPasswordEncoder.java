package com.doj.config;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;


public class OldPasswordEncoder implements PasswordEncoder {
    private final SecureRandom rng = new SecureRandom();

    private byte[] sha1Raw(String input) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        return md.digest(input.getBytes(StandardCharsets.UTF_8));
    }

    private String sha1Hex(String input) throws NoSuchAlgorithmException {
        return bytesToHex(sha1Raw(input));
    }

    private String md5Hex(String input) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        return bytesToHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    @Override
    public String encode(CharSequence rawPassword) {
        try {
            // 生成 salt = substr(sha1(rand()),0,4)
            String randVal = Long.toString(rng.nextLong());
            String salt = sha1Hex(randVal).substring(0, 4);

            byte[] sha = sha1Raw(rawPassword.toString() + salt);
            byte[] saltBytes = salt.getBytes(StandardCharsets.UTF_8);
            byte[] combined = new byte[sha.length + saltBytes.length];
            System.arraycopy(sha, 0, combined, 0, sha.length);
            System.arraycopy(saltBytes, 0, combined, sha.length, saltBytes.length);

            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        try {
            byte[] decoded = Base64.getDecoder().decode(encodedPassword);
            if (decoded.length <= 20) {
                return false;
            }

            byte[] saltBytes = Arrays.copyOfRange(decoded, 20, decoded.length);
            String salt = new String(saltBytes, StandardCharsets.UTF_8);

            // 保持与原 PHP pwCheck 行为一致（sha1(md5(password) + salt)）
            // 若要改为 sha1(raw + salt) 请设为 false
            boolean useMd5 = true;

            byte[] sha;
            if (useMd5) {
                sha = sha1Raw(md5Hex(rawPassword.toString()) + salt);
            } else {
                sha = sha1Raw(rawPassword.toString() + salt);
            }

            byte[] combined = new byte[sha.length + saltBytes.length];
            System.arraycopy(sha, 0, combined, 0, sha.length);
            System.arraycopy(saltBytes, 0, combined, sha.length, saltBytes.length);

            String calc = Base64.getEncoder().encodeToString(combined);
            return calc.equals(encodedPassword);
        } catch (Exception e) {
            return false;
        }
    }
}
