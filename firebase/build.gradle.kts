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

plugins {
    id("retrodrom.kmp-library")
    alias(libs.plugins.zacsweers.metro)
}

kotlin {
    android {
        namespace = "org.leviathan941.retrodromcompanion.firebase"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":common"))
            implementation(project(":notification"))
            implementation(project(":preferences"))
        }
        androidMain.dependencies {
            implementation(project(":resources"))

            implementation(libs.androidx.lifecycle.process)
            implementation(project.dependencies.platform(libs.google.firebase.bom))
            implementation(libs.google.firebase.messaging)
        }
    }
}
