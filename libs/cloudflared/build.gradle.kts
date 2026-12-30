plugins {
    idea
    java
    id("com.github.johnrengelman.shadow")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(8))
}

tasks.withType(JavaCompile::class) {
    options.encoding = "UTF-8"
}

artifacts {
    archives(tasks.shadowJar)
}
