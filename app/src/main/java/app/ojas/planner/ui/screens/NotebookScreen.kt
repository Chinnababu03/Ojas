package app.ojas.planner.ui.screens

import android.app.DatePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ojas.planner.domain.model.WishStatus
import app.ojas.planner.domain.util.IndianFormat
import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasLiquidIcon
import app.ojas.planner.ui.state.OjasUiState
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.LiquidGlassCard
import app.ojas.planner.ui.theme.LocalOjasColors
import app.ojas.planner.ui.theme.OjasGlassButton
import app.ojas.planner.ui.theme.OjasGlassTextField
import app.ojas.planner.ui.theme.OjasSegmentedPill
import coil.compose.AsyncImage
import java.time.LocalDate

private enum class NotebookSection { LETTERS, MOMENTS, WISHES, NOTES }

@Composable
fun NotebookScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    val context = LocalContext.current
    var section by remember { mutableStateOf(NotebookSection.LETTERS) }

    var letterTitle by remember { mutableStateOf("") }
    var letterBody by remember { mutableStateOf("") }
    var unlockDate by remember { mutableStateOf(LocalDate.now().plusDays(30).toString()) }

    var momentCaption by remember { mutableStateOf("") }
    var onlyFavoriteMoments by remember { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            vm.addPhotoMoment(momentCaption.ifBlank { "Quiet moment" }, uri)
            momentCaption = ""
        }
    }

    var wishDraft by remember { mutableStateOf("") }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }

    val today = state.todayIso

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Notebook", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, color = c.ink)
                Text("Sealed letters, photo moments, wishes & notes", fontSize = 12.sp, color = c.inkMuted)
            }
        }

        item {
            OjasSegmentedPill(
                options = listOf(
                    NotebookSection.LETTERS to "Letters",
                    NotebookSection.MOMENTS to "Moments",
                    NotebookSection.WISHES to "Wishes",
                    NotebookSection.NOTES to "Notes",
                ),
                selected = section,
                onSelect = { section = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        when (section) {
            NotebookSection.LETTERS -> {
                item {
                    LiquidGlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.SEALED_LETTER, size = 26.dp)
                            Column {
                                Text("Seal a future-self letter", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                                Text("Body stays locked until the unlock date.", fontSize = 11.sp, color = c.inkMuted)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OjasGlassTextField(value = letterTitle, onValueChange = { letterTitle = it }, placeholder = "e.g. Me, at the end of 2027")
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Unlock date", fontSize = 12.sp, color = c.inkMuted)
                            SmallPillButton("Unlocks ${IndianFormat.formatDdMmYyyy(unlockDate)}", highlighted = false) {
                                val d = IndianFormat.parseIso(unlockDate) ?: LocalDate.now().plusDays(30)
                                DatePickerDialog(context, { _, y, m, day ->
                                    unlockDate = LocalDate.of(y, m + 1, day).toString()
                                }, d.year, d.monthValue - 1, d.dayOfMonth).show()
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OjasGlassTextField(value = letterBody, onValueChange = { letterBody = it }, placeholder = "Write to your future self…", singleLine = false, minLines = 3)
                        Spacer(Modifier.height(10.dp))
                        OjasGlassButton(
                            onClick = {
                                if (letterTitle.isNotBlank() && letterBody.isNotBlank()) {
                                    vm.sealLetter(letterTitle, letterBody, unlockDate)
                                    letterTitle = ""
                                    letterBody = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OjasLiquidIcon(icon = OjasIcon.SEALED_LETTER, size = 20.dp)
                            Spacer(Modifier.width(6.dp))
                            Text("Seal letter", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                state.letters.forEach { letter ->
                    item {
                        val ready = letter.sealed && letter.unlockDate <= today
                        val locked = letter.sealed && letter.unlockDate > today
                        val remaining = IndianFormat.daysUntil(today, letter.unlockDate)
                        LiquidGlassCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    if (ready) {
                                        Text("Ready to open today", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.warnFg)
                                    } else if (locked) {
                                        Text("$remaining days remaining", fontSize = 11.sp, color = c.accent)
                                    }
                                    Text(letter.title, fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                                    Text("Written ${IndianFormat.formatDdMmYyyy(letter.writtenAt)}", fontSize = 11.sp, color = c.inkMuted)
                                }
                                IconButton(onClick = { vm.deleteLetter(letter.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            if (ready) {
                                OjasGlassButton(
                                    onClick = { vm.breakLetterSeal(letter) },
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                ) { Text("Break the seal", color = c.onAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                            } else if (locked) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.insetWell).padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OjasLiquidIcon(icon = OjasIcon.UNLOCK_LETTER, size = 22.dp)
                                    Text("Unlocks ${IndianFormat.formatDdMmYyyy(letter.unlockDate)} · Sealed safely", fontSize = 12.sp, color = c.inkMuted)
                                }
                            } else {
                                Text(
                                    letter.content,
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp,
                                    color = c.ink,
                                )
                            }
                        }
                    }
                }
            }

            NotebookSection.MOMENTS -> {
                item {
                    LiquidGlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.PHOTO_MOMENTS, size = 26.dp)
                            Column {
                                Text("Capture a photo moment", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                                Text("Private memory wall synced with your account.", fontSize = 11.sp, color = c.inkMuted)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OjasGlassTextField(
                            value = momentCaption,
                            onValueChange = { momentCaption = it },
                            placeholder = "One line about this moment…",
                        )
                        Spacer(Modifier.height(10.dp))
                        OjasGlassButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OjasLiquidIcon(icon = OjasIcon.PHOTO_MOMENTS, size = 20.dp)
                            Spacer(Modifier.width(6.dp))
                            Text("Pick photo & save", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Bloom All / Favorites Filter
                item {
                    val favCount = state.moments.count { it.favorite }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallPillButton("All (${state.moments.size})", highlighted = !onlyFavoriteMoments) { onlyFavoriteMoments = false }
                        SmallPillButton("Favorites ($favCount)", highlighted = onlyFavoriteMoments) { onlyFavoriteMoments = true }
                    }
                }

                val visibleMoments = if (onlyFavoriteMoments) state.moments.filter { it.favorite } else state.moments
                visibleMoments.forEach { m ->
                    item {
                        val imgFile = vm.resolveMomentFile(m.imageFileName)
                        LiquidGlassCard {
                            if (imgFile != null) {
                                AsyncImage(
                                    model = imgFile,
                                    contentDescription = m.caption,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp)),
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(m.caption, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 14.sp, color = c.ink)
                                    Text(IndianFormat.formatDdMmYyyy(m.date), fontSize = 11.sp, color = c.inkMuted)
                                }
                                IconButton(onClick = { vm.toggleMomentFavorite(m) }) {
                                    Icon(
                                        imageVector = if (m.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (m.favorite) Color(0xFFE63935) else c.inkMuted,
                                    )
                                }
                                IconButton(onClick = { vm.deleteMoment(m) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted)
                                }
                            }
                        }
                    }
                }
            }

            NotebookSection.WISHES -> {
                item {
                    LiquidGlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.WISHES_GOALS, size = 24.dp)
                            Text("Add a someday wish", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OjasGlassTextField(
                                value = wishDraft,
                                onValueChange = { wishDraft = it },
                                placeholder = "e.g. Visit Ladakh or learn pottery",
                                modifier = Modifier.weight(1f),
                            )
                            OjasGlassButton(
                                onClick = {
                                    if (wishDraft.isNotBlank()) {
                                        vm.addWish(wishDraft)
                                        wishDraft = ""
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            ) { Text("Add", color = c.onAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                        }
                    }
                }

                state.wishes.forEach { w ->
                    item {
                        LiquidGlassCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(w.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.ink)
                                    Text(w.status.label, fontSize = 11.sp, color = c.accent)
                                }
                                IconButton(onClick = { vm.deleteWish(w.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                WishStatus.entries.forEach { st ->
                                    SmallPillButton(st.label, highlighted = w.status == st) { vm.updateWishStatus(w, st) }
                                }
                            }
                        }
                    }
                }
            }

            NotebookSection.NOTES -> {
                item {
                    LiquidGlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.MORNING_PLAN, size = 24.dp)
                            Text("Quick note", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        }
                        Spacer(Modifier.height(8.dp))
                        OjasGlassTextField(value = noteTitle, onValueChange = { noteTitle = it }, placeholder = "Title")
                        Spacer(Modifier.height(6.dp))
                        OjasGlassTextField(value = noteBody, onValueChange = { noteBody = it }, placeholder = "Write freely…", singleLine = false, minLines = 3)
                        Spacer(Modifier.height(8.dp))
                        OjasGlassButton(
                            onClick = {
                                if (noteTitle.isNotBlank() || noteBody.isNotBlank()) {
                                    vm.addNote(noteTitle, noteBody)
                                    noteTitle = ""
                                    noteBody = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Save note", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }

                state.notes.forEach { n ->
                    item {
                        LiquidGlassCard {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(n.title, fontFamily = FontFamily.Serif, fontSize = 17.sp, color = c.ink)
                                    if (n.content.isNotBlank()) Text(n.content, fontSize = 13.sp, color = c.inkMuted)
                                }
                                IconButton(onClick = { vm.toggleNotePin(n) }) {
                                    Icon(Icons.Rounded.PushPin, "Pin", tint = if (n.pinned) c.accent else c.inkMuted, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { vm.deleteNote(n.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
