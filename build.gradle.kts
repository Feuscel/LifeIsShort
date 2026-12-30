// Security floors for transitive Android Gradle Plugin dependencies.
// Revisit on AGP upgrades with ./gradlew :buildEnvironment.
buildscript {
    dependencies {
        constraints {
            classpath(libs.tools.guava)
            classpath(libs.tools.commons)
            classpath(libs.tools.bcpkix)
            classpath(libs.tools.bcprov)
            classpath(libs.tools.bcutil)
            classpath("org.bitbucket.b_c:jose4j:0.9.6")
            classpath("org.jdom:jdom2:2.0.6.1")
            classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
        }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}
