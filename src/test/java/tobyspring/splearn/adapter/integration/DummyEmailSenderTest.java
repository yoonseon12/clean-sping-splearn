package tobyspring.splearn.adapter.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.StdIo;
import org.junitpioneer.jupiter.StdOut;

import tobyspring.splearn.domain.shared.Email;

class DummyEmailSenderTest {

    // 콘솔 출력 테스트가 가능하다.
    @Test
    @StdIo
    void dummyEmailSenderTest(StdOut stdOut) {
        //given
        DummyEmailSender dummyEmailSender = new DummyEmailSender();

        //when
        dummyEmailSender.send(new Email("toby@splearn.app"), "subject", "body");

        //then
        assertThat(stdOut.capturedLines()[0])
            .isEqualTo("DummyEmailSender send email: Email[address=toby@splearn.app]");

    }
}