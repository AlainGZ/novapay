plugins {
    id("novapay.java-conventions")
    id("org.springframework.boot")
}

dependencies {

    implementation(project(":infrastructure:entry-points:reactive-web"))
    implementation(project(":infrastructure:driven-adapters:r2dbc-postgresql"))

    implementation("org.springframework.boot:spring-boot-starter-webflux")
}