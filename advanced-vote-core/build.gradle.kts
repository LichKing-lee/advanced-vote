tasks.bootJar {
    enabled = false
}

dependencies {
    implementation("org.jspecify:jspecify")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}