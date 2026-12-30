package app.ojas.planner.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
import java.time.LocalDate
import kotlin.math.roundToInt

private enum class FitnessTab { STEPS, GYM, FOOD, SLEEP }

private val MUSCLE_GROUPS = listOf("Push", "Pull", "Legs", "Core", "Cardio", "Yoga", "Full Body")
private val MEAL_SLOTS = listOf("Breakfast", "Lunch", "Snack", "Dinner")
private val SLEEP_QUALITIES = listOf("Restful", "Okay", "Broken")

private data class FoodPreset(val name: String, val kcal: Int, val protein: Int, val carbs: Int, val fat: Int)

private val INDIAN_FOOD_PRESETS = listOf(
    FoodPreset("2 Idli + Sambar", 220, 8, 38, 3),
    FoodPreset("Dal Chawal Bowl", 380, 14, 62, 7),
    FoodPreset("Paneer Bhurji 150g", 320, 22, 10, 20),
    FoodPreset("2 Boiled Eggs", 155, 13, 1, 10),
    FoodPreset("Whey Protein Shake", 130, 24, 3, 2),
    FoodPreset("Grilled Chicken 150g", 250, 46, 0, 6),
    FoodPreset("Oats & Banana", 290, 11, 48, 6),
    FoodPreset("2 Roti + Sabzi", 310, 9, 52, 7),
)

@Composable
fun WellnessScreen(state: OjasUiState, vm: OjasViewModel) {
    val c = LocalOjasColors.current
    val context = LocalContext.current
    val selectedDate = state.selectedDateIso
    val checkIn = state.activeCheckIn
    val weekDates = remember(selectedDate) {
        IndianFormat.mondayWeekDates(IndianFormat.parseIso(selectedDate) ?: LocalDate.now())
    }

    var tab by remember { mutableStateOf(FitnessTab.STEPS) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    // Hardware Step Sensor integration (Android 10+ runtime permission safe)
    var hasActivityPerm by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val stepPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasActivityPerm = granted
        feedbackBanner = if (granted) "Live step sensor active!" else "Permission denied — use quick +500 / +1000 buttons anytime."
    }

    DisposableEffect(hasActivityPerm, selectedDate) {
        if (!hasActivityPerm) {
            onDispose { }
        } else {
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val sensor = sm?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            var baseline: Int? = null
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val total = event.values.firstOrNull()?.toInt() ?: return
                    val prev = baseline
                    baseline = total
                    if (prev != null && total > prev) {
                        vm.addSteps(selectedDate, total - prev)
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            if (sensor != null) {
                sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            }
            onDispose {
                if (sensor != null) sm?.unregisterListener(listener)
            }
        }
    }

    // Gym inputs
    var muscleGroup by remember { mutableStateOf("Push") }
    var exerciseDraft by remember { mutableStateOf("") }
    var setsDraft by remember { mutableStateOf("3") }
    var repsDraft by remember { mutableStateOf("12") }
    var weightDraft by remember { mutableStateOf("") }
    var durationDraft by remember { mutableStateOf("20") }

    // Food inputs
    var mealType by remember { mutableStateOf("Lunch") }
    var foodNameDraft by remember { mutableStateOf("") }
    var calDraft by remember { mutableStateOf("") }
    var proteinDraft by remember { mutableStateOf("") }
    var carbsDraft by remember { mutableStateOf("") }
    var fatDraft by remember { mutableStateOf("") }

    // Sleep inputs
    var sleepDraft by remember(selectedDate, checkIn.sleepHours) {
        mutableFloatStateOf(if (checkIn.sleepHours > 0f) checkIn.sleepHours else 7.5f)
    }
    var sleepQuality by remember(selectedDate, checkIn.sleepQuality) {
        mutableStateOf(checkIn.sleepQuality.ifBlank { "Restful" })
    }

    val todayWorkouts = state.workouts.filter { it.date == selectedDate }
    val todayFood = state.foodLogs.filter { it.date == selectedDate }
    val todayKcal = todayFood.sumOf { it.calories }
    val todayProtein = todayFood.sumOf { it.proteinG }
    val todayCarbs = todayFood.sumOf { it.carbsG }
    val todayFat = todayFood.sumOf { it.fatG }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Fitness & Health", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, color = c.ink)
                Text("Steps sensor, gym workouts, food macros & sleep", fontSize = 12.sp, color = c.inkMuted)
            }
        }

        item {
            OjasSegmentedPill(
                options = listOf(
                    FitnessTab.STEPS to "Steps",
                    FitnessTab.GYM to "Gym",
                    FitnessTab.FOOD to "Food",
                    FitnessTab.SLEEP to "Sleep",
                ),
                selected = tab,
                onSelect = { tab = it; feedbackBanner = null },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        feedbackBanner?.let { msg ->
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.successBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(msg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.successFg)
                }
            }
        }

        when (tab) {
            // =================================================================
            // 1. STEPS & WEEKLY MOVEMENT CHART
            // =================================================================
            FitnessTab.STEPS -> {
                item {
                    val goal = state.settings.dailyStepGoal.coerceAtLeast(1000)
                    val progress by animateFloatAsState(
                        targetValue = (checkIn.stepsCount.toFloat() / goal).coerceIn(0f, 1f),
                        animationSpec = spring(dampingRatio = 0.7f),
                        label = "stepsArc",
                    )
                    val km = checkIn.stepsCount * 0.00076
                    val estKcal = (checkIn.stepsCount * 0.04).toInt()

                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Daily Steps", fontFamily = FontFamily.Serif, fontSize = 20.sp, color = c.ink)
                            if (!hasActivityPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                SmallPillButton("Enable Live Sensor", highlighted = true) {
                                    stepPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                }
                            } else {
                                Text("Sensor active", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.successFg)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(180.dp)) {
                                drawArc(
                                    color = c.insetWell,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round),
                                )
                                drawArc(
                                    color = c.accent,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${checkIn.stepsCount}",
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = c.ink,
                                )
                                Text("of $goal steps", fontSize = 11.5.sp, color = c.inkMuted)
                                Text("${"%.2f".format(km)} km · ~$estKcal kcal", fontSize = 11.sp, color = c.accent)
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SmallPillButton("+500", highlighted = true) {
                                vm.addSteps(selectedDate, 500)
                                feedbackBanner = "+500 steps saved"
                            }
                            SmallPillButton("+1,000", highlighted = true) {
                                vm.addSteps(selectedDate, 1000)
                                feedbackBanner = "+1,000 steps saved"
                            }
                            SmallPillButton("+2,500", highlighted = false) {
                                vm.addSteps(selectedDate, 2500)
                                feedbackBanner = "+2,500 steps saved"
                            }
                            Spacer(Modifier.weight(1f))
                            SmallPillButton("Reset", highlighted = false) {
                                vm.setSteps(selectedDate, 0)
                            }
                        }
                    }
                }

                // Weekly Movement Bar Chart (Bloom §7.10)
                item {
                    val dayShort = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    val weekSteps = weekDates.map { state.checkIns[it.toString()]?.stepsCount ?: 0 }
                    val maxS = (weekSteps.maxOrNull() ?: 0).coerceAtLeast(state.settings.dailyStepGoal)
                    val activeDays = weekSteps.count { it > 0 }
                    val weekTotal = weekSteps.sum()

                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Weekly Movement", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                                Text("$weekTotal total steps · $activeDays/7 active days", fontSize = 11.5.sp, color = c.inkMuted)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().height(96.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            weekSteps.forEachIndexed { i, count ->
                                val frac = (count.toFloat() / maxS).coerceIn(0.08f, 1f)
                                val isSel = weekDates[i].toString() == selectedDate
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height((70f * if (count > 0) frac else 0.10f).dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when {
                                                    count <= 0 -> c.insetWell
                                                    isSel -> c.accent
                                                    else -> c.accent.copy(alpha = 0.55f)
                                                },
                                            ),
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Text(dayShort[i], fontSize = 10.sp, color = if (isSel) c.accent else c.inkMuted)
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // 2. GYM & WORKOUT LOGGER
            // =================================================================
            FitnessTab.GYM -> {
                item {
                    val weekIso = weekDates.map { it.toString() }.toSet()
                    val weekSessions = state.workouts.filter { it.date in weekIso }
                    val weekMinutes = weekSessions.sumOf { it.durationMin }
                    val todayVolume = todayWorkouts.sumOf { (it.sets * it.reps * it.weightKg).toInt() }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidGlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            Text("This Week", fontSize = 11.sp, color = c.inkMuted)
                            Text("${weekSessions.size} exercises", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = c.accent)
                            Text("$weekMinutes min logged", fontSize = 11.sp, color = c.inkMuted)
                        }
                        LiquidGlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            Text("Today’s Volume", fontSize = 11.sp, color = c.inkMuted)
                            Text("$todayVolume kg", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = c.successFg)
                            Text("${todayWorkouts.size} exercises", fontSize = 11.sp, color = c.inkMuted)
                        }
                    }
                }

                item {
                    LiquidGlassCard {
                        Text("Log Gym / Workout", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MUSCLE_GROUPS.forEach { mg ->
                                SmallPillButton(mg, highlighted = muscleGroup == mg) { muscleGroup = mg }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OjasGlassTextField(
                            value = exerciseDraft,
                            onValueChange = { exerciseDraft = it },
                            label = "Exercise or Activity",
                            placeholder = "e.g. Bench Press / Squats / Running / Yoga",
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasGlassTextField(
                                value = setsDraft,
                                onValueChange = { setsDraft = it.filter(Char::isDigit).take(2) },
                                label = "Sets",
                                placeholder = "3",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                            OjasGlassTextField(
                                value = repsDraft,
                                onValueChange = { repsDraft = it.filter(Char::isDigit).take(3) },
                                label = "Reps",
                                placeholder = "12",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                            OjasGlassTextField(
                                value = weightDraft,
                                onValueChange = { weightDraft = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                                label = "Weight kg",
                                placeholder = "40",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1.2f),
                            )
                            OjasGlassTextField(
                                value = durationDraft,
                                onValueChange = { durationDraft = it.filter(Char::isDigit).take(3) },
                                label = "Min",
                                placeholder = "20",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OjasGlassButton(
                            onClick = {
                                if (exerciseDraft.isNotBlank()) {
                                    vm.addWorkout(
                                        dateIso = selectedDate,
                                        muscleGroup = muscleGroup,
                                        exercise = exerciseDraft,
                                        sets = setsDraft.toIntOrNull() ?: 3,
                                        reps = repsDraft.toIntOrNull() ?: 10,
                                        weightKg = weightDraft.toDoubleOrNull() ?: 0.0,
                                        durationMin = durationDraft.toIntOrNull() ?: 15,
                                    )
                                    feedbackBanner = "Logged ${exerciseDraft.trim()} ✓"
                                    exerciseDraft = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = c.onAccent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Save Workout Set", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                item {
                    LiquidGlassCard {
                        Text("Logged workouts", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        Spacer(Modifier.height(8.dp))
                        if (state.workouts.isEmpty()) {
                            Text("No workouts logged yet — add your first lift or cardio session above.", fontSize = 12.sp, color = c.inkMuted)
                        }
                        state.workouts.take(15).forEach { w ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.insetWell)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("${w.exercise} (${w.muscleGroup})", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                                    val detail = buildList {
                                        if (w.sets > 0 && w.reps > 0) add("${w.sets} × ${w.reps}")
                                        if (w.weightKg > 0) add("${w.weightKg} kg")
                                        if (w.durationMin > 0) add("${w.durationMin} min")
                                        add(IndianFormat.formatDdMmYyyy(w.date))
                                    }.joinToString(" · ")
                                    Text(detail, fontSize = 11.sp, color = c.inkMuted)
                                }
                                IconButton(onClick = { vm.deleteWorkout(w.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // 3. FOOD & MACROS LOGGING
            // =================================================================
            FitnessTab.FOOD -> {
                item {
                    val calGoal = state.settings.dailyCalorieGoal.coerceAtLeast(800)
                    val protGoal = state.settings.dailyProteinGoalG.coerceAtLeast(20)
                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Today’s Nutrition", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                            Text("${todayFood.size} meals", fontSize = 11.5.sp, color = c.inkMuted)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Calories: $todayKcal / $calGoal kcal", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                            Text("${((todayKcal * 100f) / calGoal).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.accent)
                        }
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(c.insetWell)) {
                            Box(Modifier.fillMaxWidth((todayKcal.toFloat() / calGoal).coerceIn(0f, 1f)).height(8.dp).clip(CircleShape).background(c.accent))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Protein: ${todayProtein}g / ${protGoal}g", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = c.successFg)
                            Text("Carbs ${todayCarbs}g · Fat ${todayFat}g", fontSize = 11.5.sp, color = c.inkMuted)
                        }
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(c.insetWell)) {
                            Box(Modifier.fillMaxWidth((todayProtein.toFloat() / protGoal).coerceIn(0f, 1f)).height(7.dp).clip(CircleShape).background(c.successFg))
                        }
                    }
                }

                // Quick Indian & Everyday Meal Presets + Custom Entry
                item {
                    LiquidGlassCard {
                        Text("Log a Meal", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MEAL_SLOTS.forEach { slot ->
                                SmallPillButton(slot, highlighted = mealType == slot) { mealType = slot }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("1-Tap Indian & Fitness Presets", fontSize = 11.sp, color = c.inkMuted)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            INDIAN_FOOD_PRESETS.forEach { p ->
                                SmallPillButton("+ ${p.name} (${p.kcal})", highlighted = false) {
                                    vm.addFoodLog(selectedDate, mealType, p.name, p.kcal, p.protein, p.carbs, p.fat)
                                    feedbackBanner = "Logged ${p.name} (${p.kcal} kcal · ${p.protein}g P) ✓"
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OjasGlassTextField(
                            value = foodNameDraft,
                            onValueChange = { foodNameDraft = it },
                            label = "Custom meal / food",
                            placeholder = "e.g. Masala Dosa / Chicken Biryani / Curd Bowl",
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasGlassTextField(
                                value = calDraft,
                                onValueChange = { calDraft = it.filter(Char::isDigit).take(4) },
                                label = "kcal",
                                placeholder = "350",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                            OjasGlassTextField(
                                value = proteinDraft,
                                onValueChange = { proteinDraft = it.filter(Char::isDigit).take(3) },
                                label = "Prot g",
                                placeholder = "20",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                            OjasGlassTextField(
                                value = carbsDraft,
                                onValueChange = { carbsDraft = it.filter(Char::isDigit).take(3) },
                                label = "Carb g",
                                placeholder = "40",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                            OjasGlassTextField(
                                value = fatDraft,
                                onValueChange = { fatDraft = it.filter(Char::isDigit).take(3) },
                                label = "Fat g",
                                placeholder = "10",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OjasGlassButton(
                            onClick = {
                                if (foodNameDraft.isNotBlank()) {
                                    val kc = calDraft.toIntOrNull() ?: 250
                                    val pr = proteinDraft.toIntOrNull() ?: 0
                                    vm.addFoodLog(
                                        selectedDate, mealType, foodNameDraft, kc, pr,
                                        carbsDraft.toIntOrNull() ?: 0, fatDraft.toIntOrNull() ?: 0,
                                    )
                                    feedbackBanner = "Logged ${foodNameDraft.trim()} ($kc kcal) ✓"
                                    foodNameDraft = ""
                                    calDraft = ""
                                    proteinDraft = ""
                                    carbsDraft = ""
                                    fatDraft = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Save Meal", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                item {
                    LiquidGlassCard {
                        Text("Meals logged (${IndianFormat.formatDdMmYyyy(selectedDate)})", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                        Spacer(Modifier.height(8.dp))
                        if (todayFood.isEmpty()) {
                            Text("No meals logged yet today — tap any preset or add your meal above.", fontSize = 12.sp, color = c.inkMuted)
                        }
                        todayFood.forEach { f ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.insetWell)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(f.name, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                                    Text("${f.mealType} · ${f.calories} kcal · ${f.proteinG}g P · ${f.carbsG}g C · ${f.fatG}g F", fontSize = 11.sp, color = c.inkMuted)
                                }
                                IconButton(onClick = { vm.deleteFoodLog(f.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = c.inkMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // 4. SLEEP RHYTHM (With Visible Saved Confirmation & 7-Day History!)
            // =================================================================
            FitnessTab.SLEEP -> {
                item {
                    LiquidGlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OjasLiquidIcon(icon = OjasIcon.SLEEP_MOON, size = 28.dp)
                            Column {
                                Text("Sleep Rhythm", fontFamily = FontFamily.Serif, fontSize = 19.sp, color = c.ink)
                                Text(
                                    if (checkIn.sleepHours > 0f) "Saved for ${IndianFormat.formatDdMmYyyy(selectedDate)}: ${"%.1f".format(checkIn.sleepHours)} hrs (${checkIn.sleepQuality})"
                                    else "Drag slider and save last night’s sleep",
                                    fontSize = 11.5.sp,
                                    color = if (checkIn.sleepHours > 0f) c.successFg else c.inkMuted,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("${"%.1f".format(sleepDraft)} hours", fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = c.accent)
                        Slider(
                            value = sleepDraft,
                            onValueChange = { sleepDraft = (it * 2).roundToInt() / 2f },
                            valueRange = 3f..12f,
                            colors = SliderDefaults.colors(thumbColor = c.accent, activeTrackColor = c.accent),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SLEEP_QUALITIES.forEach { q ->
                                SmallPillButton(q, highlighted = sleepQuality == q) { sleepQuality = q }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        OjasGlassButton(
                            onClick = {
                                vm.logSleep(selectedDate, sleepDraft, sleepQuality)
                                feedbackBanner = "Saved ${"%.1f".format(sleepDraft)} hrs ($sleepQuality) for ${IndianFormat.formatDdMmYyyy(selectedDate)} ✓"
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Save Sleep Log", color = c.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }

                // 7-Day Sleep History & Visible Saved Logs
                item {
                    val savedSleeps = state.checkIns.values.filter { it.sleepHours > 0f }.sortedByDescending { it.date }
                    val avgSleep = if (savedSleeps.isNotEmpty()) savedSleeps.map { it.sleepHours }.average() else 0.0
                    LiquidGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Sleep History", fontFamily = FontFamily.Serif, fontSize = 18.sp, color = c.ink)
                            if (savedSleeps.isNotEmpty()) {
                                Text("Avg ${"%.1f".format(avgSleep)} hrs", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.accent)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        if (savedSleeps.isEmpty()) {
                            Text("Saved sleep logs will appear here immediately.", fontSize = 12.sp, color = c.inkMuted)
                        } else {
                            savedSleeps.take(7).forEach { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(c.insetWell)
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(IndianFormat.formatDdMmYyyy(entry.date), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.ink)
                                        Text(entry.sleepQuality, fontSize = 11.sp, color = c.inkMuted)
                                    }
                                    Text("${"%.1f".format(entry.sleepHours)} hrs", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.accent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
