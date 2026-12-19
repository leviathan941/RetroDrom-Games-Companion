/*
 * RetroDrom Games Companion
 * Copyright (C) 2024 Alexey Kuzin <amkuzink@gmail.com>.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.leviathan941.retrodromcompanion.IosSdk

plugins {
    id("retrodrom.kmp-library")
    alias(libs.plugins.zacsweers.metro)
}

// Names the package of the SwiftPM import's bindings, swiftPMImport.<group>.<project name>.
// Without it the group defaults to the root project's name, "Retrodrom Companion".
group = "org.leviathan941.retrodromcompanion"

kotlin {
    android {
        namespace = "org.leviathan941.retrodromcompanion.firebase"
    }
    // ADR-0008: Kotlin calls the Firebase Apple SDK's Objective-C API through the SwiftPM import.
    swiftPMDependencies {
        iosMinimumDeploymentTarget = IosSdk.DEPLOYMENT_TARGET
        swiftPackage(
            url = url("https://github.com/firebase/firebase-ios-sdk.git"),
            version = from(libs.versions.google.firebase.ios.sdk.get()),
            products = listOf(product("FirebaseMessaging")),
        )
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":common"))
            implementation(project(":notification"))
            implementation(project(":preferences"))

            implementation(libs.jetbrains.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(project(":resources"))

            implementation(libs.androidx.lifecycle.process)
            implementation(project.dependencies.platform(libs.google.firebase.bom))
            implementation(libs.google.firebase.messaging)
        }
    }
}
