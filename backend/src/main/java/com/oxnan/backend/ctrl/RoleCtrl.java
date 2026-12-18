package com.oxnan.backend.ctrl;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/roles")
public class RoleCtrl
{
    @GetMapping("/pm")
    @PreAuthorize("hasRole('PM')")
    public Map<String, Object> Pm(Authentication Auth)
    {
        return Map.of("role", "PM", "user", Auth.getName(), "status", "ok");
    }

    @GetMapping("/architect")
    @PreAuthorize("hasRole('ARCHITECT')")
    public Map<String, Object> Architect(Authentication Auth)
    {
        return Map.of("role", "ARCHITECT", "user", Auth.getName(), "status", "ok");
    }

    @GetMapping("/dev")
    @PreAuthorize("hasRole('DEV')")
    public Map<String, Object> Dev(Authentication Auth)
    {
        return Map.of("role", "DEV", "user", Auth.getName(), "status", "ok");
    }

    @GetMapping("/tester")
    @PreAuthorize("hasRole('TESTER')")
    public Map<String, Object> Tester(Authentication Auth)
    {
        return Map.of("role", "TESTER", "user", Auth.getName(), "status", "ok");
    }

    @GetMapping("/release-manager")
    @PreAuthorize("hasRole('RELEASE_MANAGER')")
    public Map<String, Object> ReleaseManager(Authentication Auth)
    {
        return Map.of("role", "RELEASE_MANAGER", "user", Auth.getName(), "status", "ok");
    }
}