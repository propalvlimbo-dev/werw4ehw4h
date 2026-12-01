plugins {
    id("java")
}

group = "com.tiktoklive"
version = "1.0.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // Доступен только при компиляции — на сервере API уже есть в самом Paper.jar,
    // поэтому плагину не нужно ничего "шейдить" или тащить с собой.
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
}

tasks.processResources {
    filteringCharset = "UTF-8"
}

tasks.jar {
    archiveBaseName.set("TikTokBridge")
    archiveVersion.set(project.version.toString())
}

tasks.compileJava {
    options.encoding = "UTF-8"
}
