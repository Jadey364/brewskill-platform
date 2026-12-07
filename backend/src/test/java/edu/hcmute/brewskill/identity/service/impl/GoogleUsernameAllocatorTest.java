package edu.hcmute.brewskill.identity.service.impl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import java.util.*;
import org.junit.jupiter.api.Test;

class GoogleUsernameAllocatorTest {
    @Test
    void locksCandidatesAndRetriesExistingNamesWithoutUsingEmail() {
        var users = mock(UserRepository.class);
        when(users.findByUsername("google.collision")).thenReturn(Optional.of(mock(User.class)));
        when(users.findByUsername("google.available")).thenReturn(Optional.empty());
        var names = new ArrayDeque<>(List.of("google.collision", "google.available"));
        assertThat(new GoogleUsernameAllocator(users, names::remove).allocate())
                .isEqualTo("google.available");
        var ordered = inOrder(users);
        ordered.verify(users).lockUsername("google.collision");
        ordered.verify(users).findByUsername("google.collision");
        ordered.verify(users).lockUsername("google.available");
        ordered.verify(users).findByUsername("google.available");
    }

    @Test
    void failsSafelyAfterRepeatedCollisions() {
        var users = mock(UserRepository.class);
        when(users.findByUsername(anyString())).thenReturn(Optional.of(mock(User.class)));
        assertThatThrownBy(
                        () ->
                                new GoogleUsernameAllocator(users, () -> "google.collision")
                                        .allocate())
                .isInstanceOf(AuthenticationFailure.class);
        verify(users, times(10)).lockUsername("google.collision");
    }
}
