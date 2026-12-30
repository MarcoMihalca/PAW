package ro.paw.cycling.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.paw.cycling.dto.UserSummaryDto;
import ro.paw.cycling.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Administrarea utilizatorilor (doar ADMIN)")
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Listează toți utilizatorii (fără parole — doar ADMIN)")
    public List<UserSummaryDto> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Returnează sumarul unui utilizator după ID (doar ADMIN)")
    public UserSummaryDto getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
}
