package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.io.IOException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth/me")
public class ProfileController {
    private final ProfileService profiles;
    private final edu.hcmute.brewskill.identity.config.AuthenticationProperties auth;

    public ProfileController(
            ProfileService profiles,
            edu.hcmute.brewskill.identity.config.AuthenticationProperties auth) {
        this.profiles = profiles;
        this.auth = auth;
    }

    @PatchMapping
    public ApiResponse<LoginResult> update(@Valid @RequestBody ProfileUpdate input) {
        return ApiResponse.success(profiles.update(input));
    }

    @PostMapping("/password")
    public ApiResponse<Notice> password(
            @Valid @RequestBody PasswordChange input,
            jakarta.servlet.http.HttpServletResponse response) {
        profiles.changePassword(input);
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                SessionCookies.cookie(auth.cookieSecure(), "").maxAge(0).build().toString());
        return ApiResponse.success(new Notice("Password changed. Please sign in again."));
    }

    @PutMapping("/avatar")
    public ApiResponse<LoginResult> upload(HttpServletRequest request) throws IOException {
        if (request.getContentLengthLong() > ProfileService.MAX_AVATAR_BYTES)
            throw new AuthenticationFailure(413, "INVALID_AVATAR", "Choose an image up to 2 MB.");
        byte[] input = request.getInputStream().readNBytes(ProfileService.MAX_AVATAR_BYTES + 1);
        return ApiResponse.success(profiles.uploadAvatar(input, request.getContentType()));
    }

    @DeleteMapping("/avatar")
    public ApiResponse<LoginResult> remove() {
        return ApiResponse.success(profiles.removeAvatar());
    }

    @GetMapping("/avatar")
    public ResponseEntity<byte[]> avatar() {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.noStore())
                .body(profiles.avatar());
    }

    public record Notice(String message) {}
}
