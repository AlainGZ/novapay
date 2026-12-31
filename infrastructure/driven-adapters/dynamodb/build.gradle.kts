plugins {
    id("novapay.java-conventions")
}

dependencies {
    implementation(project(":domain:model"))
    implementation("org.springframework.boot:spring-boot")

    implementation(platform("software.amazon.awssdk:bom:2.61.6"))
    implementation("software.amazon.awssdk:dynamodb-enhanced")
    implementation("software.amazon.awssdk:netty-nio-client")

    testImplementation("org.testcontainers:junit-jupiter")
}