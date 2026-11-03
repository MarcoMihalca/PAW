package ro.paw.cycling.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.paw.cycling.dto.UserSummaryDto;
import ro.paw.cycling.repository.UserRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    // Constructor-based Dependency Injection (recomandat de Spring)
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserSummaryDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserSummaryDto::fromEntity)
                .toList();
    }

    public UserSummaryDto getUserById(Long id) {
        return userRepository.findById(id)
                .map(UserSummaryDto::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilizatorul cu id=" + id + " nu a fost gasit."
                ));
    }
}
