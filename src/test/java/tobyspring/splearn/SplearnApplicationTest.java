package tobyspring.splearn;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;

class SplearnApplicationTest {

    // 스테틱 메서드 실행 검증 테스트
    @Test
    void run() {
        try(
            //given
            MockedStatic<SpringApplication> mockedStatic = Mockito.mockStatic(SpringApplication.class)
        ) {

            //when
            SplearnApplication.main(new String[0]);

            //then
            mockedStatic.verify(() -> SpringApplication.run(SplearnApplication.class, new String[0]));
        }

    }

}