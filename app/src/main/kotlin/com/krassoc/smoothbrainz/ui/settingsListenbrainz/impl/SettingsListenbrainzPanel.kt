package com.krassoc.smoothbrainz.ui.settingsListenbrainz.impl

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.nativeClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

import com.krassoc.smoothbrainz.R
//import com.krassoc.smoothbrainz.ui.component.AppIconButton
import com.krassoc.smoothbrainz.ui.component.AppButton
//import com.krassoc.smoothbrainz.ui.component.AppOutlinedButton
import com.krassoc.smoothbrainz.ui.component.AppTextButton
//import com.krassoc.smoothbrainz.ui.component.AppOutlinedTextField
import com.krassoc.smoothbrainz.ui.component.AppTextField
//import com.krassoc.smoothbrainz.ui.component.EnhancedCapsuleTextField
import com.krassoc.smoothbrainz.ui.icon.MyIcons

@Composable
fun SettingsListenbrainzPanel(
    onDismiss: () -> Unit,
    viewModel: SettingsListenbrainzViewModel = koinViewModel(),
) {
    val settingsUiState by viewModel.settingsUiState.collectAsStateWithLifecycle()
    SettingsListenbrainzPanel(
        onDismiss = onDismiss,
        settingsUiState = settingsUiState,
        viewModel = viewModel
        //onChangeToken = viewModel::updateToken,
    )
}

@Composable
fun SettingsListenbrainzPanel(
    settingsUiState: SettingsListenbrainzUiState,
    onDismiss: () -> Unit,
    viewModel: SettingsListenbrainzViewModel
    //onChangeToken: (token: String, username: String) -> Unit,
) {
    val configuration = LocalConfiguration.current

    /**
     * usePlatformDefaultWidth = false is use as a temporary fix to allow
     * height recalculation during recomposition. This, however, causes
     * Dialog's to occupy full width in Compact mode. Therefore max width
     * is configured below. This should be removed when there's fix to
     * https://issuetracker.google.com/issues/221643630
     */
    AlertDialog(
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = configuration.screenWidthDp.dp - 80.dp),
        onDismissRequest = { onDismiss() },
        title = {
            Text(
                text = stringResource(R.string.feature_lb_settings_impl_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            HorizontalDivider()
            Column(Modifier.verticalScroll(rememberScrollState())) {
                when (settingsUiState) {
                    SettingsListenbrainzUiState.Loading -> {
                        Text(
                            text = stringResource(R.string.feature_lb_settings_impl_loading),
                            modifier = Modifier.padding(vertical = 16.dp),
                        )
                    }

                    is SettingsListenbrainzUiState.Success -> {
                        SettingsPanel(
                            settings = settingsUiState.settings,
                            viewModel = viewModel
                            //onChangeToken = onChangeToken,
                        )
                    }
                }
                HorizontalDivider(Modifier.padding(top = 8.dp))
                LinksPanel()
            }
            //TrackScreenViewEvent(screenName = "Settings")
        },
        confirmButton = {
            PanelButton (
                text = stringResource(R.string.feature_lb_settings_impl_dismiss_dialog_button_text),
                onClick = onDismiss,
            )
        },
    )
}

// [ColumnScope] is used for using the [ColumnScope.AnimatedVisibility] extension overload composable.
@Composable
private fun ColumnScope.SettingsPanel(
    settings: UserEditableLBSettings,
    viewModel: SettingsListenbrainzViewModel
    //onChangeToken: (token: String, username: String) -> Unit,
) {
    val token            = rememberTextFieldState(settings.token?:"")
    var username         by remember { mutableStateOf(settings.username?:"") }
    var tokenStatus      by remember { mutableStateOf(TokenStatus.EMPTY) }
    if (token.text.length >0) {
        tokenStatus = TokenStatus.UNVERIFIED
    }

    val scope            = rememberCoroutineScope()
    val clipboardManager = LocalClipboard.current.nativeClipboardManager
    val context          = LocalContext.current
    val uriHandler       = LocalUriHandler.current

    LaunchedEffect(token) {
        snapshotFlow { token.text.toString() }.collectLatest {
            if (it.isEmpty()) {
                tokenStatus = TokenStatus.EMPTY
            } else {
                tokenStatus = TokenStatus.UNVERIFIED
            }
        }
    }
    //SettingsDialogSectionTitle ("Token")
    Row(
        Modifier
            .fillMaxWidth()
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SelectionContainer {
            //EnhancedCapsuleTextField(
            //AppOutlinedTextField(
            AppTextField(
                state = token,
                placeholder = stringResource(R.string.feature_lb_settings_impl_textfield_token_placeholder),
                label =stringResource(R.string.feature_lb_settings_impl_textfield_token_name),
                enabled = (tokenStatus != TokenStatus.VERIFYING),
                )
        }
        /* no room at the Inn
        Spacer(Modifier.width(8.dp))
        AppIconButton(

            description = "Paste",
            onClick = {
                val clip = clipboardManager.primaryClip
                if (clip != null) {
                    token.edit {
                        append(clip.getItemAt(0).coerceToText(context))
                    }
                }
            },
        )
         */
    }
    FlowRow(
        Modifier
            .fillMaxWidth()
            .padding(10.dp),
        //verticalAlignment = Alignment.CenterVertically,
    ) {
        PanelButton(
            text = stringResource(R.string.feature_lb_settings_impl_button_paste_name),
            enabled = (tokenStatus != TokenStatus.VERIFYING),
            onClick = {
                val clip = clipboardManager.primaryClip
                if (clip != null) {
                    token.edit {
                        append(clip.getItemAt(0).coerceToText(context))
                    }
                }
            },
            iconId = MyIcons.PasteContent,
        )
        Spacer(Modifier.width(8.dp))
        PanelButton(
            text = stringResource(R.string.feature_lb_settings_impl_button_find_name),
            enabled = (tokenStatus != TokenStatus.VERIFYING),
            onClick = {
                //Toast.makeText(context, "Open LB settings", Toast.LENGTH_LONG).show()
                uriHandler.openUri(TOKEN_SETTINGS_URL)
            },
        )
        Spacer(Modifier.width(8.dp))
        PanelButton(
            text = when (tokenStatus) {
                TokenStatus.VERIFIED -> stringResource(R.string.feature_lb_settings_impl_button_save_name)
                TokenStatus.VERIFYING -> stringResource(R.string.feature_lb_settings_impl_button_verifying_name)
                else -> stringResource(R.string.feature_lb_settings_impl_button_verify_name)
            },
            enabled = (tokenStatus != TokenStatus.VERIFYING && tokenStatus != TokenStatus.EMPTY),
            onClick = {
                if (tokenStatus != TokenStatus.VERIFIED) {
                    // Verify
                    tokenStatus = TokenStatus.VERIFYING
                    scope.launch {
                        var validateResults = false
                        val verifyResults = viewModel.verifyToken(token.text.toString())
                        verifyResults.onSuccess {
                            if (it.valid) {
                                validateResults = true
                                tokenStatus = TokenStatus.VERIFIED
                                username = it.username?:""
                                Toast.makeText(context, "Token found for user $username", Toast.LENGTH_LONG).show()
                            }
                        }
                        if (!validateResults) {
                            tokenStatus = TokenStatus.UNVERIFIED
                            Toast.makeText(context, "Token not found", Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    // Save
                    /*
                      IListenbrainzUserSettings
                        fun setListenBrainzUserAccount(listenBrainzToken: String, listenBrainzUsername: String)
                        fun updateListenBrainzRateLimit(remaining: Int, limit: Int, reset: Long, resetIn: Int)  show progress bar
                     */
                    viewModel.updateToken(token.text.toString(), username)
                    Toast.makeText(context, "Saved login details for $username", Toast.LENGTH_LONG).show()
                    tokenStatus = TokenStatus.UNVERIFIED // seems weird but makes sense
                }
            },
        )
    }
}

@Composable
private fun SettingsDialogSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun PanelButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    iconId: Int? = null
) {
    if (iconId == null) {
        AppButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }else {
        AppButton(
            onClick = onClick,
            modifier = Modifier.padding(horizontal = 8.dp),
            leadingIcon = { Icon(painter = painterResource(iconId), contentDescription = null) },
            enabled = enabled,
            text = {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        )
    }
}
@Composable
fun SettingsDialogThemeChooserRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
        )
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}

//@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LinksPanel() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(
            space = 16.dp,
            alignment = Alignment.CenterHorizontally,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        val uriHandler = LocalUriHandler.current
        AppTextButton(
            onClick = { uriHandler.openUri(PRIVACY_POLICY_URL) },
        ) {
            Text(text = stringResource(R.string.feature_settings_impl_about))
        }
    }
}
/*
@Preview
@Composable
private fun PreviewSettingsDialog() {
    MyApplicationTheme() {
        SettingsListenbrainzPanel(
            onDismiss = {},
            settingsUiState = SettingsListenbrainzUiState.Success(
                UserEditableLBSettings(
                    token = "token",
                    username = "jackduckworth",
                ),
            ),
            //onChangeToken = {token, username -> Unit},
        )
    }
}

@Preview
@Composable
private fun PreviewSettingsDialogLoading() {
    MyApplicationTheme() {
        SettingsListenbrainzPanel(
            onDismiss = {},
            settingsUiState = SettingsListenbrainzUiState.Loading,
            viewModel =
            //onChangeToken = {token, username -> Unit},
        )
    }
}
*/
enum class TokenStatus {
    EMPTY,
    UNVERIFIED,
    VERIFYING,
    VERIFIED
}
private const val TOKEN_SETTINGS_URL = "https://listenbrainz.org/settings/"
private const val PRIVACY_POLICY_URL = "https://policies.google.com/privacy"
