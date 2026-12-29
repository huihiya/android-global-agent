package com.itos.coui.effect

import androidx.compose.runtime.compositionLocalOf

/** 统一控制 COUI 描边与内光晕, 不控制模糊、材质、跟手光或外投影。 */
val LocalCouiContourGlowEnabled = compositionLocalOf { true }

/** 统一控制实时背景采样与 AGSL 渐进模糊（低端设备/低配流畅档可关闭以消除多通道离屏渲染）。 */
val LocalCouiLiveBlurEnabled = compositionLocalOf { true }
