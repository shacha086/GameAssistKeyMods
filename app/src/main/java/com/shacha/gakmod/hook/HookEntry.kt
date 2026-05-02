package com.shacha.gakmod.hook

import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.yukihookapi.annotation.xposed.InjectYukiHookWithXposed
import com.highcapable.yukihookapi.hook.factory.configs
import com.highcapable.yukihookapi.hook.factory.encase
import com.highcapable.yukihookapi.hook.factory.prefs
import com.highcapable.yukihookapi.hook.log.YLog
import com.highcapable.yukihookapi.hook.param.PackageParam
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
                hookSkillMaxCount(bridge)
                hookClickMaxCount(bridge)
            }
            YLog.info("Hooking completed")
        }
    }

    private fun PackageParam.hookSkillMaxCount(bridge: DexKitBridge) {
        val GameAssistKeySkillEditView = bridge.findClass {
            searchPackages("business.module.assistkey.skill")
            matcher {
                modifiers = Modifier.PUBLIC
                usingStrings("GameAssistKeySkillEditView")
            }
        }.trace().singleOrNull()?.name?.toClass()?.resolve() ?: run {
            YLog.error("Failed to find GameAssistKeySkillEditView class")
            return
        }
        GameAssistKeySkillEditView.firstMethodOrNull { name = "initListener" }?.hook {
            after {
                val viewBinding =
                    GameAssistKeySkillEditView.firstMethodOrNull { name = "getViewBinding" }
                        ?.of(instance)?.invoke()
                        ?: YLog.error("Failed to find GameAssistKeySkillEditView.getViewBinding method")
                val seekBar = viewBinding.javaClass.resolve().firstFieldOrNull {
                    type = "com.coui.appcompat.seekbar.COUISeekBar"
                }?.of(viewBinding)?.get() ?: run {
                    YLog.error("Failed to get GameAssistKeySkillEditView->COUISeekBar instance")
                    return@after
                }
                YLog.info("Successfully hooked GameAssistKeySkillEditView.initListener, modifying seek bar")
                val setMax = seekBar.javaClass.resolve().firstMethodOrNull {
                    name = "setMax"
                    parameters(Int::class.java)
                }?.of(seekBar) ?: run {
                    YLog.error("Failed to find GameAssistKeySkillEditView->setMax method")
                    return@after
                }
                val maxValue = prefs("options").getInt("skill_max_count", 100)
                setMax.invoke(maxValue - 1)
                YLog.info("Successfully modified GameAssistKeySkill")
            }
        } ?: YLog.error("Failed to find GameAssistKeySkillEditView.initListener method")
    }
    private fun PackageParam.hookClickMaxCount(bridge: DexKitBridge) {
        val GameAssistKeyClickEditView = bridge.findClass {
            searchPackages("business.module.assistkey.click")
            matcher {
                modifiers = Modifier.PUBLIC
                usingStrings("GameAssistKeyClickEditView")
            }
        }.trace().singleOrNull()?.name?.toClass()?.resolve() ?: run {
            YLog.error("Failed to find GameAssistKeyClickEditView class")
            return
        }
        GameAssistKeyClickEditView.firstMethodOrNull { name = "initListener" }?.hook {
            after {
                val viewBinding =
                    GameAssistKeyClickEditView.firstMethodOrNull { name = "getViewBinding" }
                        ?.of(instance)?.invoke()
                        ?: YLog.error("Failed to find GameAssistKeyClickEditView.getViewBinding method")
                val seekBar = viewBinding.javaClass.resolve().firstFieldOrNull {
                    type = "com.coui.appcompat.seekbar.COUISeekBar"
                }?.of(viewBinding)?.get() ?: run {
                    YLog.error("Failed to get GameAssistKeyClickEditView->COUISeekBar instance")
                    return@after
                }
                YLog.info("Successfully hooked GameAssistKeyClickEditView.initListener, modifying seek bar")
                val setMax = seekBar.javaClass.resolve().firstMethodOrNull {
                    name = "setMax"
                    parameters(Int::class.java)
                }?.of(seekBar) ?: run {
                    YLog.error("Failed to find GameAssistKeyClickEditView->setMax method")
                    return@after
                }
                val maxValue = prefs("options").getInt("click_max_count", 100)
                setMax.invoke(maxValue - 2)
                YLog.info("Successfully modified GameAssistKeyClick")
            }
        } ?: YLog.error("Failed to find GameAssistKeyClickEditView.initListener method")
    }
}


fun <T> T.trace(): T {
    YLog.debug(this)
    return this
}