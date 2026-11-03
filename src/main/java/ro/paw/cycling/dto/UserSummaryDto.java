package ro.paw.cycling.dto;

import ro.paw.cycling.domain.entity.User;
import ro.paw.cycling.domain.enums.UserRole;

import java.time.LocalDateTime;

/**
 * DTO pentru expunerea datelor unui utilizator in raspunsurile REST JSON.
 * Nu include campul sensibil passwordHash din entitatea User.
 */
public record UserSummaryDto(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        UserRole role,
        LocalDateTime createdAt
) {
    public static UserSummaryDto fromEntity(User user) {
        return new UserSummaryDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
