package com.paflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * [폴더] com.paflow : 프로그램의 시작점
 * [역할] 서버를 켜는 클래스. 실행하면 스프링이 이 폴더 아래의 클래스를 찾아 준비함
 */
// @SpringBootApplication: 이 클래스가 스프링 부트 프로그램의 시작점임을 알림
// 이 폴더(com.paflow)와 그 아래 폴더를 모두 훑어서 @Service, @RestController 등이 붙은 클래스를 찾아 Bean으로 등록함
// 그래서 이 파일은 가장 바깥 폴더에 있어야 함
@SpringBootApplication
public class PaflowApplication {

	// [역할] 서버를 시작함
	public static void main(String[] args) {
		// 서버를 켜는 줄. 컨테이너를 만들고, Bean을 준비해 서로 주입하고, 요청을 받을 웹 서버(8080)를 실행함
		// PaflowApplication.class: 어느 클래스를 기준으로 시작할지 알려 줌. args: 실행할 때 함께 받은 옵션
		SpringApplication.run(PaflowApplication.class, args);
	}

}