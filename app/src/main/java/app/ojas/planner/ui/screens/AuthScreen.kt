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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Person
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
import app.ojas.planner.domain.model.DayPillarStat
import app.ojas.planner.ui.components.CairnVisual
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasAmbientCanvas
import app.ojas.planner.ui.theme.OjasGlassButton
import app.ojas.planner.ui.theme.OjasGlassTextField
import app.ojas.planner.ui.theme.OjasSegmentedPill

private enum class AuthTab { SIGN_IN, REGISTER }

private val SHOWCASE_PILLARS = listOf(
    DayPillarStat("Schedule", 4, 5, 0xFF007AFF),
    DayPillarStat("Care", 3, 4, 0xFFD97757),
    DayPillarStat("Priorities", 3, 3, 0xFF228FA3),
    DayPillarStat("Habits", 4, 4, 0xFF516D40),
)

/**
 * Custom built-from-scratch iOS Liquid Glass Login & Register screen backed by
 * Ojas's isolated Supabase Auth (`ojas` schema) + instant offline local Guest option.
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(Modifier.height(12.dp))

            // Brand emblem + breathing Cairn
            Image(
                painter = painterResource(id = R.drawable.ic_ojas_icon),
                contentDescription = "Ojas app emblem",
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, c.specularTop, RoundedCornerShape(16.dp)),
            )
            Spacer(Modifier.height(10.dp))
            CairnVisual(pillars = SHOWCASE_PILLARS)

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Welcome to Ojas",
                fontFamily = FontFamily.Serif,
                fontSize = 30.sp,
                fontWeight = FontWeight.Medium,
                color = c.ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Your calm rhythm for daily life, care, reflection, and clarity.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = c.inkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
            )

            Spacer(Modifier.height(22.dp))

            // Frosted iOS Liquid Glass Auth Card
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
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(c.accentSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.MarkEmailRead, null, tint = c.accent, modifier = Modifier.size(24.dp))
                        }
                        Text(
                            text = "Verify your email",
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp,
                            color = c.ink,
                        )
                        Text(
                            text = "We sent a confirmation link to ${state.authPendingVerificationEmail}. Once confirmed, sign in to sync your Ojas data across devices.",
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
                                    Icon(Icons.Rounded.Person, null, tint = c.inkMuted, modifier = Modifier.size(18.dp))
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
                                Icon(Icons.Rounded.Email, null, tint = c.inkMuted, modifier = Modifier.size(18.dp))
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
                                Icon(Icons.Rounded.Lock, null, tint = c.inkMuted, modifier = Modifier.size(18.dp))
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

            // Instant Offline Local Mode
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { vm.continueLocally() }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Continue locally without an account",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.inkMuted,
                )
            }

            Text(
                text = "Offline SQLite + separate private photos · Sync anytime you sign in.",
                fontSize = 11.sp,
                color = c.inkMuted.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
