package com.oxnan.backend.ctrl;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.oxnan.backend.model.User;
import com.oxnan.backend.repo.UserRepo;
import com.oxnan.backend.security.JwtSvc;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthCtrl
{
    private final UserRepo Repo;
    private final JwtSvc Jwt;
    private final GoogleIdTokenVerifier Verifier;

    public AuthCtrl(
            UserRepo Repo,
            JwtSvc Jwt,
            @Value("${app.google.client-id}") String ClientId)
    {
        this.Repo=Repo;
        this.Jwt=Jwt;
        this.Verifier=new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(ClientId))
                .build();
    }

    public record GoogleReq(String idToken)
    {
    }

    @PostMapping("/google")
    public ResponseEntity<?> LoginWithGoogle(@RequestBody GoogleReq req)
    {
        try
        {
            GoogleIdToken GToken=Verifier.verify(req.idToken());
            if (GToken==null)
            {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid Google ID token"));
            }

            GoogleIdToken.Payload Pay=GToken.getPayload();
            String Email=Pay.getEmail();

            User Doc=Repo.findByEmail(Email).orElse(null);
            if (Doc==null)
            {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Email not registered"));
            }

            String Token=Jwt.MakeToken(Doc.getEmail(), Doc.getRole());

            return ResponseEntity.ok(Map.of(
                    "token", Token,
                    "email", Doc.getEmail(),
                    "name", Doc.getName()==null ? "" : Doc.getName(),
                    "role", Doc.getRole().name()
            ));
        }
        catch (Exception Ex)
        {
            Ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Google verification failed"));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> Me(Authentication Auth)
    {
        String Email=Auth.getName();
        User Doc=Repo.findByEmail(Email).orElse(null);

        if (Doc==null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
        }

        return ResponseEntity.ok(Map.of(
                "email", Doc.getEmail(),
                "name", Doc.getName()==null ? "" : Doc.getName(),
                "role", Doc.getRole().name()
        ));
    }
}