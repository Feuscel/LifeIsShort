// Security floors for transitive Android Gradle Plugin dependencies.
// Revisit on AGP upgrades with ./gradlew :buildEnvironment.
buildscript {
    dependencies {
        constraints {
            classpath("com.google.guava:guava:33.7.2-jre")
            classpath("org.apache.commons:commons-lang3:3.18.0")
            classpath("org.bitbucket.b_c:jose4j:0.9.6")
            classpath("org.jdom:jdom2:2.0.6.1")
            classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
            val bouncyCastle = "1.86"
            classpath("org.bouncycastle:bcpkix-jdk18on:$bouncyCastle")
            classpath("org.bouncycastle:bcprov-jdk18on:$bouncyCastle")
            classpath("org.bouncycastle:bcutil-jdk18on:$bouncyCastle")
        }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}
