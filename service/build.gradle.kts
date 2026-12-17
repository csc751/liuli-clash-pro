plugins {
    kotlin("android")
    id("kotlinx-serialization")
    id("com.android.library")
}

dependencies {
    implementation(project(":core"))
    implementation(project(":common"))

    implementation(libs.kotlin.coroutine)
    implementation(libs.kotlin.serialization.json)
    implementation(libs.androidx.core)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.kaidl.runtime)
    implementation(libs.rikkax.multiprocess)
    implementation(files("libs/room-generated.jar"))
}

android {
    sourceSets.getByName("main") {
        java.srcDir("src/generated")
        kotlin.srcDir("src/generated")
    }
}
