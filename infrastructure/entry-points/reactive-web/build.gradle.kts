plugins {
    id("novapay.java-conventions")
}

dependencies {
    implementation(project(":domain:usecase"))
    implementation("org.springframework.boot:spring-boot-starter-webflux")
}