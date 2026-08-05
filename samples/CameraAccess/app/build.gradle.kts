/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 * All rights reserved.
 *
 * This source code is licensed under the license found in the
 * LICENSE file in the root directory of this source tree.
 */

import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.jetbrains.kotlin.android)
  alias(libs.plugins.compose.compiler)
}

val localProperties =
    Properties().apply {
      val localPropertiesFile = rootProject.file("local.properties")
      if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use(::load)
      }
    }

/**
 * Reads a build setting from a Gradle property first (`-P<name>` or the
 * `ORG_GRADLE_PROJECT_<name>` environment variable, which is how CI injects secrets), then falls
 * back to `local.properties` for local development.
 */
// Blank counts as unset: CI injects an empty string for every secret that is not configured, and a
// half-configured signing config fails deep inside packageRelease with a misleading message.
val buildSetting: (String) -> String? = { name ->
  (providers.gradleProperty(name).orNull ?: localProperties.getProperty(name))?.takeIf {
    it.isNotBlank()
  }
}

// Release signing is opt-in: when these are not supplied the release build falls back to the
// checked-in sample keystore so local builds keep working without any extra setup.
val releaseStoreFile = buildSetting("release_store_file")?.let { file(it) }?.takeIf { it.exists() }
val releaseStorePassword = buildSetting("release_store_password")
val releaseKeyAlias = buildSetting("release_key_alias")
val releaseKeyPassword = buildSetting("release_key_password")
val hasReleaseSigning =
    releaseStoreFile != null &&
        releaseStorePassword != null &&
        releaseKeyAlias != null &&
        releaseKeyPassword != null

// CI sets this so a missing or misspelled signing secret fails loudly instead of silently
// producing an APK signed with the checked-in sample keystore.
if (buildSetting("require_release_signing").toBoolean() && !hasReleaseSigning) {
  throw GradleException(
      "Release signing is required but not fully configured. Set release_store_file, " +
          "release_store_password, release_key_alias, and release_key_password " +
          "(release_store_file must point at an existing keystore).")
}

android {
  namespace = "com.meta.wearable.dat.externalsampleapps.cameraaccess"
  compileSdk = 36

  buildFeatures { buildConfig = true }

  defaultConfig {
    applicationId = "com.meta.wearable.dat.externalsampleapps.cameraaccess"
    minSdk = 31
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    // Meta Wearables Device Access Toolkit Setup
    // Without Developer Mode, these values need to be set with credentials from the app registered
    // in Wearables Developer Center
    manifestPlaceholders["mwdat_application_id"] = buildSetting("mwdat_application_id") ?: ""
    manifestPlaceholders["mwdat_client_token"] = buildSetting("mwdat_client_token") ?: ""
  }

  signingConfigs {
    getByName("debug") {
      storeFile = file("sample.keystore")
      storePassword = "sample"
      keyAlias = "sample"
      keyPassword = "sample"
    }
    if (hasReleaseSigning) {
      create("release") {
        storeFile = releaseStoreFile
        storePassword = releaseStorePassword
        keyAlias = releaseKeyAlias
        keyPassword = releaseKeyPassword
      }
    }
  }

  buildTypes {
    release {
      // Off for Developer Mode diagnostic builds, so a problem can be attributed to the app
      // rather than to R8 having stripped something.
      isMinifyEnabled = buildSetting("release_minify")?.toBoolean() ?: true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig =
          if (hasReleaseSigning) signingConfigs.getByName("release")
          else signingConfigs.getByName("debug")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }

dependencies {
  implementation(libs.androidx.activity.compose)
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.exifinterface)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.material.icons.extended)
  implementation(libs.androidx.material3)
  implementation(libs.kotlinx.collections.immutable)
  implementation(libs.mwdat.core)
  implementation(libs.mwdat.camera)
  implementation(libs.mwdat.mockdevice)
  androidTestImplementation(libs.androidx.ui.test.junit4)
  androidTestImplementation(libs.androidx.test.uiautomator)
  androidTestImplementation(libs.androidx.test.rules)
}
