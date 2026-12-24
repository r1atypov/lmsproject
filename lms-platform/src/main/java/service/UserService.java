package service;

import dto.LmsDtos.CreateUserRequest;
import entity.*;
import repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;

    @Transactional
    public User createUser(CreateUserRequest req) {
        if (userRepository.findByEmail(req.email()).isPresent()) {
            throw new IllegalStateException("Пользователь с таким email уже существует");
        }
        User user = new User();
        user.setName(req.name());
        user.setEmail(req.email());
        user.setRole(req.role());

        if (req.bio() != null) {
            Profile profile = new Profile();
            profile.setBio(req.bio());
            profile.setUser(user);
            user.setProfile(profile);
        }

        log.info("Создан пользователь {} с ролью {}", req.email(), req.role());
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
    }
}
