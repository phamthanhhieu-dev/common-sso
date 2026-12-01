package com.commonsso.platform.common.configuration.security;

import com.commonsso.platform.common.configuration.properties.SecurityProperties;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
@RequiredArgsConstructor
public class JwkConfiguration {

    private final SecurityProperties securityProperties;

    @Bean
    public JwtEncoder jwtEncoder(JWKSource<SecurityContext> jwkSource) {
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    public JWKSource<SecurityContext> jwkSource() {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            byte[] privateKeyBytes = Base64.getDecoder().decode(
                    new String(
                            securityProperties.getPrivateKeyLocation().getInputStream().readAllBytes(),
                            StandardCharsets.UTF_8
                    ).replaceAll("-----BEGIN PRIVATE KEY-----|-----END PRIVATE KEY-----|\\s", "")
            );

            byte[] publicKeyBytes = Base64.getDecoder().decode(
                    new String(
                            securityProperties.getPublicKeyLocation().getInputStream().readAllBytes(),
                            StandardCharsets.UTF_8
                    ).replaceAll("-----BEGIN PUBLIC KEY-----|-----END PUBLIC KEY-----|\\s", "")
            );

            RSAPrivateKey privateKey = (RSAPrivateKey) keyFactory.generatePrivate(
                    new PKCS8EncodedKeySpec(privateKeyBytes)
            );

            RSAPublicKey publicKey = (RSAPublicKey) keyFactory.generatePublic(
                    new X509EncodedKeySpec(publicKeyBytes)
            );

            RSAKey rsaKey = new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID(securityProperties.getKeyId())
                    .build();

            JWKSet jwkSet = new JWKSet(rsaKey);

            return (jwkSelector, securityContext) -> jwkSelector.select(jwkSet);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to initialize RSA key pair", exception);
        }
    }
}