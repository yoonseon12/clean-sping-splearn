package tobyspring.splearn.domain.member;

public class MockPasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(String password) {
        return password.toUpperCase();
    }

    @Override
    public boolean matches(String password, String passwordHash) {
        return encode(password).equals(passwordHash);
    }
}
