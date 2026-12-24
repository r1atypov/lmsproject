package web;

import dto.LmsDtos.*;
import service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final AssignmentService assignmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Long createUser(@RequestBody @Valid CreateUserRequest request) {
        return userService.createUser(request).getId();
    }

    @GetMapping("/{id}/assignments")
    public List<AssignmentShortDto> getUserAssignments(@PathVariable Long id) {
        return assignmentService.getAssignmentsForStudent(id).stream()
                .map(AssignmentShortDto::from)
                .toList();
    }
}
