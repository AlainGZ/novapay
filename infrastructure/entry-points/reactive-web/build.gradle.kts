plugins {
    id("novapay.java-conventions")
}

dependencies {
    implementation(project(":domain:usecase"))
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-security")

    implementation("io.jsonwebtoken:jjwt-api:0.13.0")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.13.0")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.13.0")
    runtimeOnly("jakarta.servlet:jakarta.servlet-api")

    testImplementation("org.springframework.security:spring-security-test")


}