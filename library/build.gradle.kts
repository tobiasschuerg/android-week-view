plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.baselineprofile)
    `maven-publish`
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

kotlin {
    // Every public declaration must be marked as such, so nothing becomes API by accident.
    explicitApi()
}

android {
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }

    namespace = "de.tobiasschuerg.weekview"
    resourcePrefix = "weekview_"

    lint {
        targetSdk = 37
    }

    testOptions {
        targetSdk = 37
    }
}

baselineProfile {
    // Recorded by :baselineprofile against the sample app; only the library's own classes are shipped.
    filter {
        include("de.tobiasschuerg.weekview.**")
        exclude("de.tobiasschuerg.weekview.sample.**")
    }
}

dependencies {
    baselineProfile(project(":baselineprofile"))
    // Compose BOM
    implementation(platform(libs.compose.bom))

    // Compose dependencies
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui.geometry)
    implementation(libs.compose.ui.text)

    // Compose debugging tools
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    // Test dependencies
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

    // Android Test dependencies
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "com.github.tobiasschuerg"
                version = rootProject.extra["libVersion"] as String

                pom {
                    name = "Android Week View"
                    description = "Android library for displaying weekly schedules and timetables with Jetpack Compose"
                    url = "https://github.com/tobiasschuerg/android-week-view"
                    inceptionYear = "2018"
                    licenses {
                        license {
                            name = "MIT License"
                            url = "https://opensource.org/license/mit"
                            distribution = "repo"
                        }
                    }
                    developers {
                        developer {
                            id = "tobiasschuerg"
                            name = "Tobias Schürg"
                        }
                    }
                    scm {
                        connection = "scm:git:https://github.com/tobiasschuerg/android-week-view.git"
                        developerConnection = "scm:git:ssh://git@github.com/tobiasschuerg/android-week-view.git"
                        url = "https://github.com/tobiasschuerg/android-week-view"
                    }
                }
            }
        }
    }
}
