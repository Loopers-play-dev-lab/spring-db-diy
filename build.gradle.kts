plugins {
    id("java")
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

    // 프록시
    implementation("cglib:cglib:3.3.0")
    implementation("org.objenesis:objenesis:3.4")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    jvmArgs("--add-opens", "java.base/java.lang=ALL-UNNAMED")
}

tasks.register<JavaExec>("run") {
    group = "application"
    mainClass.set("com.diy.app.DiyDbApplication")
    classpath = sourceSets["main"].runtimeClasspath
    jvmArgs("--add-opens", "java.base/java.lang=ALL-UNNAMED")
}
