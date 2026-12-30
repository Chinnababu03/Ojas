package app.ojas.planner.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.R
import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasLiquidIcon
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasAmbientCanvas
import app.ojas.planner.ui.theme.OjasGlassButton
import app.ojas.planner.ui.theme.OjasGlassTextField
import app.ojas.planner.ui.theme.OjasSegmentedPill

private enum class AuthTab { SIGN_IN, REGISTER }

/**
 * Pure iOS Liquid Glass Login & Register screen backed by Ojas's isolated
 * Supabase Auth (`ojas` schema) + instant offline local mode.
 */
@Composable
fun AuthScreen(
    state: OjasUiState,
    vm: OjasViewModel,
) {
    val c = LocalOjasColors.current
    var tab by remember { mutableStateOf(AuthTab.SIGN_IN) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    OjasAmbientCanvas {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(Modifier.height(14.dp))

            // Prominent glowing Ojas App Emblem (zero stones!)
            Box(
                modifier = Modifier
                    .size(126.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0x59FFB02E),
                                c.accent.copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(98.dp)
                        .shadow(22.dp, RoundedCornerShape(28.dp), ambientColor = Color(0x55D97757))
                        .clip(RoundedCornerShape(28.dp))
                        .background(c.cardPaper)
                        .border(1.5.dp, c.specularTop, RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_ojas_icon),
                        contentDescription = "Ojas app emblem",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Welcome to Ojas",
                fontFamily = FontFamily.Serif,
                fontSize = 32.sp,
                fontWeight = FontWeight.Medium,
                color = c.ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Your calm rhythm for daily life, fitness, care, and clarity.",
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                color = c.inkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp),
            )

            Spacer(Modifier.height(26.dp))

            LiquidGlassCard(cornerRadius = 28.dp, contentPadding = PaddingValues(20.dp)) {
                OjasSegmentedPill(
                    options = listOf(AuthTab.SIGN_IN to "Sign in", AuthTab.REGISTER to "Create account"),
                    selected = tab,
                    onSelect = {
                        tab = it
                        vm.clearAuthMessages()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(18.dp))

                if (state.authPendingVerificationEmail != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(c.accentSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            OjasLiquidIcon(icon = OjasIcon.SEALED_LETTER, size = 34.dp)
                        }
                        Text(
                            text = "Verify your email",
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp,
                            color = c.ink,
                        )
                        Text(
                            text = "We sent a confirmation link to ${state.authPendingVerificationEmail}. Once confirmed, sign in to sync Ojas across devices.",
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = c.inkMuted,
                            textAlign = TextAlign.Center,
                        )
                        OjasGlassButton(
                            onClick = {
                                tab = AuthTab.SIGN_IN
                                vm.clearAuthMessages()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Back to Sign in", color = c.onAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AnimatedVisibility(visible = tab == AuthTab.REGISTER) {
                            OjasGlassTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = "Display name",
                                placeholder = "How Ojas greets you",
                                leading = {
                                    OjasLiquidIcon(icon = OjasIcon.PROFILE, size = 22.dp)
                                },
                            )
                        }

                        OjasGlassTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                if (state.authError != null) vm.clearAuthMessages()
                            },
                            label = "Email address",
                            placeholder = "you@example.com",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            leading = {
                                OjasLiquidIcon(icon = OjasIcon.INBOX_TRAY, size = 22.dp)
                            },
                        )

                        OjasGlassTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                if (state.authError != null) vm.clearAuthMessages()
                            },
                            label = if (tab == AuthTab.REGISTER) "Password (8+ characters)" else "Password",
                            placeholder = "••••••••",
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            leading = {
                                OjasLiquidIcon(icon = OjasIcon.UNLOCK_LETTER, size = 22.dp)
                            },
                            trailing = {
                                Icon(
                                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = c.inkMuted,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { showPassword = !showPassword },
                                )
                            },
                        )

                        state.authError?.let { err ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.dangerBg)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Text(err, fontSize = 12.sp, color = c.dangerFg)
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        OjasGlassButton(
                            onClick = {
                                if (tab == AuthTab.SIGN_IN) {
                                    vm.signIn(email, password)
                                } else {
                                    vm.register(name, email, password)
                                }
                            },
                            loading = state.authBusy,
                            enabled = email.isNotBlank() && password.length >= 6,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 14.dp),
                        ) {
                            Text(
                                text = if (tab == AuthTab.SIGN_IN) "Sign in to Ojas" else "Create private account",
                                color = c.onAccent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { vm.continueLocally() }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Continue without an account",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.inkMuted,
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
