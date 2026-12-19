package com.kurdautolink.app.core

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock

class DuplicateAppHelperTest {

    @Test
    fun knownVariantsContainsStandardPackages() {
        assertTrue(DuplicateAppHelper.KNOWN_VARIANTS.contains("com.kurdautolink.app.play"))
        assertTrue(DuplicateAppHelper.KNOWN_VARIANTS.contains("com.kurdautolink.app"))
        assertTrue(DuplicateAppHelper.KNOWN_VARIANTS.contains("com.kurdautolink.app.rustore"))
    }

    @Test
    fun detectsConflictingPlayStoreVersionWhenRunningAsCustom() {
        val context = mock(Context::class.java)
        val pm = mock(PackageManager::class.java)
        `when`(context.packageName).thenReturn("com.kurdautolink.app")
        `when`(context.packageManager).thenReturn(pm)

        val info = PackageInfo().apply { packageName = "com.kurdautolink.app.play" }
        `when`(pm.getPackageInfo("com.kurdautolink.app.play", 0)).thenReturn(info)

        val conflict = DuplicateAppHelper.findConflictingPackage(context)
        assertEquals("com.kurdautolink.app.play", conflict)
    }

    @Test
    fun returnsNullWhenNoConflictInstalled() {
        val context = mock(Context::class.java)
        val pm = mock(PackageManager::class.java)
        `when`(context.packageName).thenReturn("com.kurdautolink.app")
        `when`(context.packageManager).thenReturn(pm)

        `when`(pm.getPackageInfo("com.kurdautolink.app.play", 0))
            .thenThrow(PackageManager.NameNotFoundException())
        `when`(pm.getPackageInfo("com.kurdautolink.app.rustore", 0))
            .thenThrow(PackageManager.NameNotFoundException())

        val conflict = DuplicateAppHelper.findConflictingPackage(context)
        assertNull(conflict)
    }

    @Test
    fun detectsCustomVersionWhenRunningAsPlayStore() {
        val context = mock(Context::class.java)
        val pm = mock(PackageManager::class.java)
        `when`(context.packageName).thenReturn("com.kurdautolink.app.play")
        `when`(context.packageManager).thenReturn(pm)

        val info = PackageInfo().apply { packageName = "com.kurdautolink.app" }
        `when`(pm.getPackageInfo("com.kurdautolink.app", 0)).thenReturn(info)

        val conflict = DuplicateAppHelper.findConflictingPackage(context)
        assertEquals("com.kurdautolink.app", conflict)
    }

    @Test
    fun detectsCustomVersionWhenRunningAsRuStore() {
        val context = mock(Context::class.java)
        val pm = mock(PackageManager::class.java)
        `when`(context.packageName).thenReturn("com.kurdautolink.app.rustore")
        `when`(context.packageManager).thenReturn(pm)

        `when`(pm.getPackageInfo("com.kurdautolink.app.play", 0))
            .thenThrow(PackageManager.NameNotFoundException())
        val info = PackageInfo().apply { packageName = "com.kurdautolink.app" }
        `when`(pm.getPackageInfo("com.kurdautolink.app", 0)).thenReturn(info)

        val conflict = DuplicateAppHelper.findConflictingPackage(context)
        assertEquals("com.kurdautolink.app", conflict)
    }
}



