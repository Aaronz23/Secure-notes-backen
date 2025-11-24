package com.secure.notes.config;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorConfig;
import com.warrenstrange.googleauth.ICredentialRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class GoogleAuthConfig {

    @Bean
    public GoogleAuthenticatorConfig googleAuthenticatorConfig() {
        return new GoogleAuthenticatorConfig.GoogleAuthenticatorConfigBuilder()
                .setTimeStepSizeInMillis(TimeUnit.SECONDS.toMillis(30))
                .setWindowSize(3)
                .setNumberOfScratchCodes(5)
                .setCodeDigits(6)
                .build();
    }

    @Bean
    public GoogleAuthenticator googleAuthenticator(GoogleAuthenticatorConfig config,
                                                   ICredentialRepository credentialRepository) {
        GoogleAuthenticator authenticator = new GoogleAuthenticator(config);
        authenticator.setCredentialRepository(credentialRepository);
        return authenticator;
    }
}