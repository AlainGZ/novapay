plugins {
    id("novapay.java-conventions")
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":domain:model"))
    implementation(project(":domain:usecase"))

    implementation(project(":infrastructure:entry-points:reactive-web"))
    implementation(project(":infrastructure:driven-adapters:r2dbc-postgresql"))
    implementation(project(":infrastructure:driven-adapters:dynamodb"))

    implementation("org.springframework.boot:spring-boot-starter-webflux")
}

tasks.named("jar"){enabled = false}