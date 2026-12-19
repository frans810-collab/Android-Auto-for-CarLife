package com.kurdautolink.app.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.kurdautolink.app.R
import com.kurdautolink.app.core.Pcm16Gain
import com.kurdautolink.app.ui.components.Option
import com.kurdautolink.app.ui.components.PickSetting

/**
 * Picker for the ICCOA microphone PCM16 gain factor, clamped to [Pcm16Gain.MIN]..[Pcm16Gain.MAX].
 */
@Composable
internal fun IccoaMicrophoneGainSetting(initial: Int, onChange: (Int) -> Unit) {
    var gain by remember(initial) { mutableIntStateOf(Pcm16Gain.clamp(initial)) }
    PickSetting(
        title = stringResource(R.string.iccoa_mic_gain),
        options = (Pcm16Gain.MIN..Pcm16Gain.MAX).map {
            Option(stringResource(R.string.iccoa_mic_gain_value, it))
        },
        chosen = gain - Pcm16Gain.MIN,
        about = stringResource(R.string.iccoa_mic_gain_about)
    ) { index ->
        gain = index + Pcm16Gain.MIN
        onChange(gain)
    }
}



