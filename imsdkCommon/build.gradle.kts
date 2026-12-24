import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.wire)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ImsdkCommon"
            isStatic = true
        }
    }
    sourceSets {
        commonMain.dependencies {
            api(libs.wire.runtime)
        }
    }
    android {
        namespace = "com.qinxue.zz.snow.kmp.imsdk.common"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
}

wire {
    sourcePath {
        srcDir("src/commonMain/kotlin/com/qinxue/zz/snow/kmp/imsdk/common/proto")
    }
    kotlin {
    }
}
