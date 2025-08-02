package tobyspring.splearn.adapter.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SecurePasswordEncoderTest {

    private final SecurePasswordEncoder securePasswordEncoder = new SecurePasswordEncoder();
    @Test
    void securePasswordEncoderTest() {
        //given
        String originalPassword = "password";
        String encodedPassword = securePasswordEncoder.encode(originalPassword);

        //when
        boolean matches = securePasswordEncoder.matches(originalPassword, encodedPassword);

        //then
        assertThat(matches).isTrue();
    }
}