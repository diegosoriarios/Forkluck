package app.forkluck.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.forkluck.core.designsystem.component.PrimaryButton
import app.forkluck.core.designsystem.component.ScreenScaffold
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.ui.decide.components.PantryField
import app.forkluck.voice.VoiceInputController
import app.forkluck.voice.VoiceInputStatus
import app.forkluck.voice.rememberVoiceInputController
import org.koin.compose.viewmodel.koinViewModel

/**
 * The post-onboarding landing: one question, typed or spoken, and the fridge field. Submitting opens
 * the "Here's tonight" results screen; work does not happen in place here.
 */
@Composable
fun HomeScreen(
    onOpenProfile: () -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
    voice: VoiceInputController = rememberVoiceInputController(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val voiceState by voice.state.collectAsStateWithLifecycle()
    val colors = ForkluckTheme.colors
    val spacing = ForkluckTheme.spacing

    LaunchedEffect(voiceState.transcript) {
        if (voiceState.transcript.isNotBlank()) {
            viewModel.onQueryChange(voiceState.transcript)
        }
    }

    val listening = voiceState.status == VoiceInputStatus.Listening
    val submit: () -> Unit = { viewModel.submit()?.let(onSearch) }

    ScreenScaffold(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "FORKLUCK",
                style = ForkluckTheme.typography.section,
                color = colors.textSecondary,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onOpenProfile,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = colors.textSecondary,
                    disabledContentColor = colors.actionDisabledContent,
                ),
            ) {
                Text(
                    text = "Profile",
                    style = ForkluckTheme.typography.button,
                )
            }
        }

        Spacer(Modifier.height(spacing.x6))
        Text(
            text = "What do you want to eat today?",
            style = ForkluckTheme.typography.display,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(spacing.x3))
        Text(
            text = "One question. Two answers: one lighter, one faster.",
            style = ForkluckTheme.typography.body,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(spacing.x8))

        QuestionField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            onSubmit = submit,
            listening = listening,
            onVoiceClick = {
                if (listening) voice.stop() else voice.start()
            },
        )

        voiceState.message?.let { message ->
            Spacer(Modifier.height(spacing.x2))
            Text(
                text = message,
                style = ForkluckTheme.typography.meta,
                color = colors.textSecondary,
            )
        }

        state.errorMessage?.let { message ->
            Spacer(Modifier.height(spacing.x2))
            Text(
                text = message,
                style = ForkluckTheme.typography.meta,
                color = colors.textSecondary,
            )
        }

        Spacer(Modifier.height(spacing.x6))
        PantryField(
            items = state.pantry,
            isEditorOpen = state.isPantryEditorOpen,
            draft = state.pantryDraft,
            onDraftChange = viewModel::onPantryDraftChange,
            onSubmit = viewModel::onPantrySubmit,
            onOpen = viewModel::onOpenPantryEditor,
            onRemove = viewModel::onRemovePantry,
        )

        Spacer(Modifier.height(spacing.x8))
        PrimaryButton(
            text = "Show me two",
            onClick = submit,
            enabled = state.canSubmit,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(spacing.x8))
    }
}

@Composable
private fun QuestionField(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    listening: Boolean,
    onVoiceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ForkluckTheme.colors
    val shapes = ForkluckTheme.shapes
    val sizes = ForkluckTheme.sizes
    val spacing = ForkluckTheme.spacing
    val placeholder = "Tell us what you're craving"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.innerShape)
            .background(colors.surfaceCard)
            .border(sizes.borderWidth, colors.border, shapes.innerShape)
            .padding(spacing.x4),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = sizes.controlHeight)
                .semantics { contentDescription = placeholder },
            textStyle = ForkluckTheme.typography.title.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.textPrimary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isBlank()) {
                        Text(
                            text = placeholder,
                            style = ForkluckTheme.typography.title,
                            color = colors.textMuted,
                        )
                    }
                    innerTextField()
                }
            },
        )

        Spacer(Modifier.height(spacing.x2))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onVoiceClick,
                colors = ButtonDefaults.textButtonColors(contentColor = colors.textPrimary),
            ) {
                Text(
                    text = if (listening) "Listening…" else "Speak",
                    style = ForkluckTheme.typography.button,
                )
            }
            if (listening) {
                Spacer(Modifier.width(spacing.x2))
                Text(
                    text = "Tap to stop",
                    style = ForkluckTheme.typography.meta,
                    color = colors.textSecondary,
                )
            }
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = onSubmit,
                enabled = value.isNotBlank(),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = colors.textPrimary,
                    disabledContentColor = colors.actionDisabledContent,
                ),
            ) {
                Text(
                    text = "Show me two",
                    style = ForkluckTheme.typography.button,
                )
            }
        }
    }
}
