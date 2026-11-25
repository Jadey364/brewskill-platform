package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.*;

public interface ProfileService {
    int MAX_AVATAR_BYTES = 2 * 1024 * 1024;

    LoginResult update(ProfileUpdate input);

    void changePassword(PasswordChange input);

    LoginResult uploadAvatar(byte[] input, String contentType);

    LoginResult removeAvatar();

    byte[] avatar();
}
