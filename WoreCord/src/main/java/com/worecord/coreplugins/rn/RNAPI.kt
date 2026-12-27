/*
 * This file is part of WoreCord, an Android Discord client mod.
 * Copyright (c) 2024 Juby210 & Vendicated
 * Licensed under the Open Software License version 3.0
 */

package com.worecord.coreplugins.rn

import android.content.Context
import com.worecord.entities.CorePlugin
import com.worecord.updater.ManagerBuild
import com.discord.api.user.UserProfile
import de.robv.android.xposed.XposedBridge

internal class RNAPI : CorePlugin(Manifest("RNAPI")) {
    override val isHidden = true
    override val isRequired = true

    override fun load(context: Context) {
        XposedBridge.makeClassInheritable(UserProfile::class.java)

        if (ManagerBuild.hasPatches("1.1.1")) patchGlobalName()
        else logger.warn("Base app outdated, cannot patch display names")

        patchUserProfile(logger, patcher)
        patchPrivateUserProfile(patcher)
        patchDefaultAvatars()
        patchUsername()
        patchStickers()
        patchMessageEmbeds()

        if (ManagerBuild.hasInjector("2.1.2")) patchAuditLog()
        else logger.warn("Base app outdated, cannot patch audit log")
    }

    override fun start(context: Context) {}
    override fun stop(context: Context) {}
}
