plugins {
    id("java")
    id("com.diffplug.spotless") version "8.12.0"
}

group = "com.diy"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // 클래스패스 스캔 (DI 컨테이너, 엔티티 탐색)
    implementation("org.reflections:reflections:0.10.2")

    // 데이터베이스
    implementation("com.h2database:h2:2.2.224")
    implementation("com.mysql:mysql-connector-j:8.4.0")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testImplementation("org.mockito:mockito-core:5.25.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

spotless {
    // init 커밋 이후 추가·수정한 파일만 검사한다 (기존 제공 코드는 포매팅 대상에서 제외)
    ratchetFrom("78c116e19632b990121d6ede809ae218e1bba252")
    java {
        // 버전을 고정해야 포매터 업그레이드가 의도치 않은 대량 diff를 만들지 않는다
        palantirJavaFormat("2.103.0")
        formatAnnotations()
    }
    kotlinGradle {
        ktlint()
    }
}

tasks.register<JavaExec>("run") {
    group = "application"
    mainClass.set("com.diy.app.DiyDbApplication")
    classpath = sourceSets["main"].runtimeClasspath
}
