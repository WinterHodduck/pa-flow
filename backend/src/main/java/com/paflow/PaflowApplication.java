package com.paflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * [폴더] com.paflow : 프로그램의 시작점
 * [역할] 서버를 켜는 클래스. 실행하면 스프링이 이 폴더 아래의 클래스를 찾아 준비함
 */
@SpringBootApplication
public class PaflowApplication {

	// [역할] 서버를 시작함
	public static void main(String[] args) {
		SpringApplication.run(PaflowApplication.class, args);
	}

}
