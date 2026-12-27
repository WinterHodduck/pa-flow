package com.paflow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/*
 * [폴더] test : 코드가 맞게 움직이는지 자동으로 확인하는 곳. 서비스에는 포함되지 않음
 * [역할] 서버가 오류 없이 켜질 준비가 되는지 확인하는 테스트
 */
@SpringBootTest
class PaflowApplicationTests {

	// [역할] 설정이 잘못됐으면 이 테스트가 실패함. 안이 비어 있어도 준비 과정 자체가 검사임
	@Test
	void contextLoads() {
	}

}
