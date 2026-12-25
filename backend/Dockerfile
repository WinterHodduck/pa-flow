# 1단계: JDK로 코드를 빌드해 실행 파일(jar)을 만듦
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew && ./gradlew bootJar --no-daemon

# 2단계: 실행에 필요한 JRE와 jar만 담음 (소스와 빌드 도구는 빼서 크기를 줄임)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
CMD ["java", "-jar", "app.jar"]
