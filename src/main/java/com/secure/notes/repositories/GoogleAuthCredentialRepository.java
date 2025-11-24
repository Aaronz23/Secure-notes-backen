package com.secure.notes.repositories;

import com.warrenstrange.googleauth.ICredentialRepository;
import com.secure.notes.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class GoogleAuthCredentialRepository implements ICredentialRepository {

    private final UserRepository userRepository;

    @Autowired
    public GoogleAuthCredentialRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public String getSecretKey(String userName) {
        Optional<User> user = userRepository.findByUserName(userName);
        return user.map(User::getTotpSecret).orElse(null);
    }

    @Override
    public void saveUserCredentials(String userName,
                                    String secretKey,
                                    int validationCode,
                                    List<Integer> scratchCodes) {
        Optional<User> userOptional = userRepository.findByUserName(userName);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setTotpSecret(secretKey);
            userRepository.save(user);
        }
    }
}