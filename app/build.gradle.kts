plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.sotpnmain"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.sotpnmain"
        minSdk = 27
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation("com.google.android.material:material:1.11.0")
}

tasks.register<Javadoc>("javadoc") {
    source = android.sourceSets.getByName("main").java.srcDirs
    classpath += project.files(android.getBootClasspath().join(File.pathSeparator))
    setDestinationDir(file("${project.buildDir}/outputs/javadoc"))
    options {
        (this as StandardJavadocDocletOptions).apply {
            links("https://developer.android.com/reference")
            links("https://docs.oracle.com/javase/8/docs/api/")
            addStringOption("Xdoclint:none", "-quiet")
            encoding = "UTF-8"
        }
    }
}