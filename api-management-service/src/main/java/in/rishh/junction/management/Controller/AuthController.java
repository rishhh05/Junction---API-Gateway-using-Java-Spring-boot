package in.rishh.junction.management.Controller;

import in.rishh.junction.management.Service.AuthenticationService;
import in.rishh.junction.management.dto.requestDto.AuthenticationRequest;
import in.rishh.junction.management.dto.responseDto.AuthenticationResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/auth")
public class AuthController {
    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody AuthenticationRequest authRequest){
        return ResponseEntity.ok(authenticationService.login(authRequest));
    }
}
