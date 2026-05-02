package com.shacha.gakmod.hook

import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.yukihookapi.annotation.xposed.InjectYukiHookWithXposed
import com.highcapable.yukihookapi.hook.factory.configs
import com.highcapable.yukihookapi.hook.factory.encase
import com.highcapable.yukihookapi.hook.log.YLog
import com.highcapable.yukihookapi.hook.xposed.proxy.IYukiHookXposedInit
import org.luckypray.dexkit.DexKitBridge
import org.luckypray.dexkit.result.ClassData
import org.luckypray.dexkit.result.ClassDataList
import java.lang.reflect.Modifier

@InjectYukiHookWithXposed
class HookEntry : IYukiHookXposedInit {

    override fun onInit() = configs {
        debugLog {
            tag = "GameAssistKeyMods"
        }
    }

    override fun onHook() = encase {
        try {
            System.loadLibrary("dexkit")
        } catch (e: UnsatisfiedLinkError) {
            YLog.error("Failed to load dexkit native library", e)
            return@encase
        }
        loadApp("com.oplus.games") {
            DexKitBridge.create(this.appInfo.sourceDir).use { bridge ->
                val GameAssistKeySkillEditView = bridge.findClass {
                    searchPackages("business.module.assistkey.skill")
                    matcher {
                        modifiers = Modifier.PUBLIC
                        usingStrings("GameAssistKeySkillEditView")
                    }
                }.trace().singleOrNull()?.name?.toClass()?.resolve() ?: run {
                    YLog.error("Failed to find GameAssistKeySkillEditView class")
                    return@use
                }
                GameAssistKeySkillEditView.firstMethodOrNull { name = "initListener" }?.hook {
                    after {
                        val viewBinding =
                            GameAssistKeySkillEditView.firstMethodOrNull { name = "getViewBinding" }
                                ?.of(instance)?.invoke()
                                ?: YLog.error("Failed to find getViewBinding method")
                        val seekBar = viewBinding.javaClass.resolve().firstFieldOrNull {
                            type = "com.coui.appcompat.seekbar.COUISeekBar"
                        }?.of(viewBinding)?.get() ?: run {
                            YLog.error("Failed to get COUISeekBar instance")
                            return@after
                        }
                        YLog.info("Successfully hooked initListener, modifying seek bar")
                        val setMax = seekBar.javaClass.resolve().firstMethodOrNull {
                            name = "setMax"
                            parameters(Int::class.javaPrimitiveType!!)
                        }?.of(seekBar) ?: run {
                            YLog.error("Failed to find setMax method")
                            return@after
                        }
                        setMax.invoke(100 - 1)
                    }
                } ?: YLog.error("Failed to find initListener method")
            }
        }
        YLog.info("Hooking completed")
    }
}


fun <T> T.trace(): T {
    YLog.info(this)
    return this
}