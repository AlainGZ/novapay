plugins {
    `java-library`

}

group = "co.com.novapay"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

java {
    toolchain {

        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {

    implementation(platform("org.springframework.boot:spring-boot-dependencies:3.5.16"))


    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.projectreactor:reactor-test")
}

tasks.withType<Test> {
    useJUnitPlatform()
}