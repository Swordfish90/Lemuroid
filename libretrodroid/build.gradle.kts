plugins {
    id("com.android.library")
    id("kotlin-android")
}

// LibretroDroid 0.14.0, vendored so that "play together" can hook into the frame loop (see NETPLAY.md).
android {
    namespace = "com.swordfish.libretrodroid"

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")

        externalNativeBuild {
            cmake {
                arguments("-DANDROID_STL=c++_static")
            }
        }
    }

    externalNativeBuild {
        cmake {
            version = "3.22.1"
            path = file("src/main/cpp/CMakeLists.txt")
        }
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(kotlin(deps.libs.kotlin.stdlib))
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.5.1")
}
