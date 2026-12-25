package com.messmate;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// The logged-in user edits their OWN profile. Who they are comes from the login token,
// so nobody can change someone else's profile.
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PutMapping
    public UserInfo update(@RequestBody ProfileRequest request, Authentication authentication) {
        return profileService.update(authentication.getName(), request);
    }
}
