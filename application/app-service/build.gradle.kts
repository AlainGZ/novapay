plugins {
    id("novapay.java-conventions")
    id("org.springframework.boot")
}

dependencies {

    implementation(project(":infrastructure:entry-points:reactive-web"))

    implementation("org.springframework.boot:spring-boot-starter-webflux")
}