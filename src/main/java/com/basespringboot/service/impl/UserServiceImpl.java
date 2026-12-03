package com.basespringboot.service.impl;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.HexFormat;
import java.util.Optional;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.basespringboot.entity.User;
import com.basespringboot.repository.UserRepository;
import com.basespringboot.service.JwtService;
import com.basespringboot.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    // Password hashing with the JDK only, so that no extra dependency is needed
    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int PBKDF2_ITERATIONS = 210_000;
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int HASH_LENGTH_BITS = 256;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Override
    public Optional<String> login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> passwordMatches(password, user.getPassword()))
                .map(jwtService::generateToken);
    }

    @Override
    public Optional<User> register(String username, String password) {
        if (userRepository.existsByUsername(username)) {
            return Optional.empty();
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(hashPassword(password));
        try {
            return Optional.of(userRepository.save(user));
        } catch (DataIntegrityViolationException e) {
            // Two registrations of the same username at the same time: the
            // unique constraint on users.username decides the winner.
            return Optional.empty();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasUsers() {
        return userRepository.count() > 0;
    }

    private static String hashPassword(String password) {
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(password, salt, PBKDF2_ITERATIONS);
        return PBKDF2_ITERATIONS + "$" + HexFormat.of().formatHex(salt) + "$" + HexFormat.of().formatHex(hash);
    }

    private static boolean passwordMatches(String password, String stored) {
        String[] parts = stored.split("\\$");
        if (parts.length != 3) {
            return false;
        }
        try {
            byte[] salt = HexFormat.of().parseHex(parts[1]);
            byte[] expectedHash = HexFormat.of().parseHex(parts[2]);
            byte[] actualHash = pbkdf2(password, salt, Integer.parseInt(parts[0]));
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException e) {
            // Corrupted stored hash (bad iterations count, odd or invalid hex)
            return false;
        }
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, HASH_LENGTH_BITS);
            return SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 password hashing is not available", e);
        }
    }
}
