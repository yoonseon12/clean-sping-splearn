package tobyspring.splearn.domain.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProfileTest {

    @Test
    @DisplayName("address 을 생성한다.")
    void initTest(){
        //given
        String address = "toby";

        //when
        var profile = new Profile(address);

        //then
        assertThat(profile).isNotNull();
    }

    @Test
    @DisplayName("허용하지 않는 패턴의 address 이 주어질 때 예외가 발생한다.")
    void invalidPatternTest(){
        //given
        String address = "&!프로필주소@&";

        //when && then
        assertThatThrownBy(() -> new Profile(address))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("15자리 초과의 address 이 주어질 때 예외가 발생한다.")
    void overLengthTest(){
        //given
        String address = "A".repeat(16);

        //when && then
        assertThatThrownBy(() -> new Profile(address))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("url 메서드가 URL을 반환한다.")
    void urlTest() {
        //given
        var profile = new Profile("toby");

        //when
        String url = profile.url();

        //then
        assertThat(url).isEqualTo("@toby");
    }
}