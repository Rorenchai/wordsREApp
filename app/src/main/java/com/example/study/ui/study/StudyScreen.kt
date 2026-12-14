package com.example.study.ui.study

import com.example.study.ui.components.hyperBackgroundBrush
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.study.data.db.StudyStatus
import com.example.study.data.db.WordEntity
import com.example.study.ui.components.DuoButton
import com.example.study.ui.components.DuoButtonStyle
import com.example.study.ui.components.FilterChips
import com.example.study.ui.components.FlipCard
import com.example.study.ui.components.ProgressTrack
import com.example.study.ui.components.RewardBurst
import com.example.study.ui.components.SingleLineWord
import com.example.study.ui.components.StatusPill
import com.example.study.ui.games.GameSection
import com.example.study.ui.theme.DuoBackground
import com.example.study.ui.theme.DuoBlue
import com.example.study.ui.theme.DuoBorder
import com.example.study.ui.theme.DuoCard
import com.example.study.ui.theme.DuoGold
import com.example.study.ui.theme.DuoGreen
import com.example.study.ui.theme.DuoSurface
import com.example.study.ui.theme.DuoTextPrimary
import com.example.study.ui.theme.DuoTextSecondary
import com.example.study.ui.theme.DuoSuccess
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import androidx.compose.material.icons.filled.School
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.study.R

@Composable
fun StudyScreen(
    onOpenPlan: () -> Unit,
    onOpenGame: (game: String, planMode: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val viewModel: StudyViewModel = viewModel(factory = StudyViewModel.factory(context))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showReward by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refreshFromDatabase() }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    // 学习时长统计：学习页可见期间计时，离开页面或切后台时上报
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.onStudySessionStart()
                Lifecycle.Event.ON_STOP -> viewModel.onStudySessionStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    DisposableEffect(Unit) {
        viewModel.onStudySessionStart()
        onDispose { viewModel.onStudySessionStop() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(hyperBackgroundBrush())
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            StudyHeroHeader(state = state)
            // 计划与今日目标合并成一条紧凑置顶栏，滚动时固定在顶部
            StudyTopBar(
                state = state,
                onOpenPlan = onOpenPlan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(top = 2.dp, bottom = 6.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(top = 6.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (state.hasPlan && state.planLibrary == state.library && state.planTodayNewTotal > 0) {
                    PlanTodayStrip(state = state, onOpenPlan = onOpenPlan)
                }
                FilterChips(selected = state.filter, onSelect = viewModel::setFilter)
                StudyCard(
                    state = state,
                    onFlip = viewModel::flip,
                    onSpeak = viewModel::speakCurrentWord,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onNext = viewModel::nextWord,
                    onPrevious = viewModel::previousWord
                )
                StatusActionRow(
                    state = state,
                    onMark = { status ->
                        viewModel.markStatus(status)
                        if (status == StudyStatus.MASTERED && state.flipped) showReward = true
                    }
                )
                // 游戏入口移到单词卡片下方，原底部「游戏」页改为单词总览
                GameSection(onOpenGame = onOpenGame)
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 18.dp, vertical = 8.dp)
        )
        RewardBurst(
            visible = showReward,
            title = "掌握 +1",
            subtitle = "保持这个节奏！",
            onFinished = { showReward = false }
        )
        if (!state.initialized || state.startupError != null || state.preparingLibrary) {
            StartupSplash(
                error = state.startupError,
                onRetry = viewModel::retryStartup
            )
        }
    }
}

@Composable
private fun PlanTodayStrip(state: StudyUiState, onOpenPlan: () -> Unit) {
    val remaining = (state.planTodayNewTotal - state.planTodayNewLearned).coerceAtLeast(0)
    val progress = if (state.planTodayNewTotal <= 0) 0f else {
        (state.planTodayNewLearned.toFloat() / state.planTodayNewTotal).coerceIn(0f, 1f)
    }
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DuoCard)
            .border(2.dp, DuoBorder, shape)
            .clickable(onClick = onOpenPlan)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = if (remaining > 0) "今日计划新词" else "今日计划新词已完成",
                style = MaterialTheme.typography.labelMedium,
                color = DuoTextSecondary
            )
            Text(
                text = if (remaining > 0) {
                    "还剩 $remaining 个 · 首页卡片会优先出现"
                } else {
                    "已完成 ${state.planTodayNewLearned}/${state.planTodayNewTotal} · 待复习 ${state.planDueReviewCount} 个"
                },
                style = MaterialTheme.typography.bodySmall,
                color = DuoTextPrimary
            )
        }
        Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxSize(),
                color = DuoGreen,
                trackColor = DuoBorder,
                strokeWidth = 4.dp
            )
            Text(
                text = "${state.planTodayNewLearned}/${state.planTodayNewTotal}",
                style = MaterialTheme.typography.labelSmall,
                color = DuoTextSecondary
            )
        }
    }
}

@Composable
private fun StartupSplash(error: String?, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(hyperBackgroundBrush()),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = "应用图标",
                modifier = Modifier.size(92.dp)
            )
            Spacer(Modifier.height(22.dp))
            if (error == null) {
                CircularProgressIndicator(color = DuoGreen)
                Spacer(Modifier.height(14.dp))
                Text("正在准备词库", style = MaterialTheme.typography.titleMedium, color = DuoTextPrimary)
                Text("首次启动只需一次，请稍候…", style = MaterialTheme.typography.bodySmall, color = DuoTextSecondary)
            } else {
                Text("词库准备失败", style = MaterialTheme.typography.titleMedium, color = DuoTextPrimary)
                Spacer(Modifier.height(6.dp))
                Text(error, style = MaterialTheme.typography.bodySmall, color = DuoTextSecondary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                DuoButton(text = "重试", onClick = onRetry)
            }
        }
    }
}

@Composable
private fun StudyHeroHeader(state: StudyUiState) {
    val dateText = remember {
        java.time.LocalDate.now().format(
            java.time.format.DateTimeFormatter.ofPattern("M月d日 EEEE", java.util.Locale.CHINA)
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "学习",
                style = MaterialTheme.typography.headlineLarge,
                color = DuoTextPrimary
            )
            Text(
                text = dateText,
                style = MaterialTheme.typography.bodySmall,
                color = DuoTextSecondary
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(DuoCard)
                .border(1.dp, DuoBorder.copy(alpha = 0.7f), RoundedCornerShape(percent = 50))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = DuoGold,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (state.streak > 0) "连续 ${state.streak} 天" else "开始积累",
                style = MaterialTheme.typography.labelSmall,
                color = DuoTextPrimary
            )
        }
    }
}

@Composable
private fun StudyTopBar(
    state: StudyUiState,
    onOpenPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.08f))
                .clip(RoundedCornerShape(18.dp))
                .background(DuoCard)
                .border(1.dp, DuoBorder.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenPlan)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "备考计划",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuoTextSecondary
                )
                Text(
                    text = if (state.hasPlan) "剩余 ${state.planDaysLeft} 天" else "去创建",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuoBlue
                )
            }
            Text(
                text = if (state.hasPlan) {
                    "已学 ${state.learnedWords}/${state.planTargetWords}"
                } else {
                    "按备考日期规划"
                },
                style = MaterialTheme.typography.bodySmall,
                color = DuoTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            MiniProgress(
                progress = if (state.hasPlan && state.planTargetWords > 0) {
                    state.learnedWords.toFloat() / state.planTargetWords
                } else {
                    0f
                }
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.08f))
                .clip(RoundedCornerShape(18.dp))
                .background(DuoCard)
                .border(1.dp, DuoBorder.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 今日目标以首页实际学习为准，计划只作为辅助任务提示。
            val goalDone = state.todayStudied
            val goalTotal = state.dailyGoal
            val goalProgress = state.goalProgress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "今日目标",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuoTextSecondary
                )
                Text(
                    text = "$goalDone/$goalTotal",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuoBlue
                )
            }
            Text(
                text = if (goalDone >= goalTotal && goalTotal > 0) "已完成" else {
                    "还差 ${(goalTotal - goalDone).coerceAtLeast(0)} 个"
                },
                style = MaterialTheme.typography.bodySmall,
                color = DuoTextPrimary
            )
            MiniProgress(progress = goalProgress)
        }
    }
}

@Composable
private fun MiniProgress(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(DuoBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(DuoGreen)
        )
    }
}

@Composable
private fun PlanCard(state: StudyUiState, onOpenPlan: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DuoCard)
            .border(2.dp, if (state.hasPlan) DuoBlue else DuoBorder, shape)
            .clickable(onClick = onOpenPlan)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (state.hasPlan) "📅 ${state.planName}" else "备考计划",
                style = MaterialTheme.typography.titleMedium,
                color = DuoTextPrimary
            )
            Text(
                text = if (state.hasPlan) "查看计划 ›" else "创建计划 ›",
                style = MaterialTheme.typography.labelMedium,
                color = DuoBlue
            )
        }
        if (state.hasPlan) {
            Text(
                text = "距考试 ${state.planDaysLeft} 天 · 已学 ${state.planLearnedWords} / ${state.planTargetWords} 词",
                style = MaterialTheme.typography.bodySmall,
                color = DuoTextSecondary
            )
            Text(
                text = "今日新词 ${state.planTodayNewLearned} / ${state.planTodayNewTotal} 个 · 待复习 ${state.planDueReviewCount} 个",
                style = MaterialTheme.typography.bodyMedium,
                color = DuoTextPrimary
            )
            val progress = if (state.planTargetWords <= 0) 0f else {
                (state.planLearnedWords.toFloat() / state.planTargetWords).coerceIn(0f, 1f)
            }
            ProgressTrack(progress = progress, modifier = Modifier.fillMaxWidth())
        } else {
            Text(
                text = "按备考日期安排每日新词与复习，考试前完成多轮巩固。",
                style = MaterialTheme.typography.bodySmall,
                color = DuoTextSecondary
            )
        }
    }
}

@Composable
private fun StudyHeader(state: StudyUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = if (state.streak > 0) DuoGold else DuoTextSecondary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "${state.streak} 天连续",
                style = MaterialTheme.typography.titleMedium,
                color = DuoTextPrimary
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(DuoSurface)
                    .border(2.dp, DuoBorder, RoundedCornerShape(percent = 50))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = state.library,
                    style = MaterialTheme.typography.labelMedium,
                    color = DuoTextSecondary
                )
            }
        }
    }
}

@Composable
private fun DailyGoalCard(state: StudyUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DuoSurface)
            .border(2.dp, DuoBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "今日目标",
                style = MaterialTheme.typography.titleMedium,
                color = DuoTextPrimary
            )
            Text(
                text = "${state.todayStudied} / ${state.dailyGoal}",
                style = MaterialTheme.typography.titleMedium,
                color = if (state.goalReached) DuoGreen else DuoBlue
            )
        }
        ProgressTrack(progress = state.goalProgress, modifier = Modifier.fillMaxWidth())
        val remaining = (state.dailyGoal - state.todayStudied).coerceAtLeast(0)
        Text(
            text = if (state.goalReached) {
                "今日目标已完成，继续复习也很棒"
            } else {
                "再学 $remaining 个不同单词即可完成今日目标"
            },
            style = MaterialTheme.typography.bodySmall,
            color = DuoTextSecondary
        )
    }
}

/**
 * 卡片手势：左右翻面，上滑下一个、下滑上一个。
 * 在 Initial pass 拦截拖动，避免背面 verticalScroll 吃掉上下滑手势；轻点仍交给卡片内容处理。
 */
private fun Modifier.cardSwipeGestures(
    onFlip: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
): Modifier = this.pointerInput(onFlip, onNext, onPrevious) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var dx = 0f
        var dy = 0f
        var dragging = false
        var pressed: Boolean
        do {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            pressed = event.changes.any { it.pressed }
            if (change.pressed) {
                val delta = change.positionChange()
                dx += delta.x
                dy += delta.y
                if (!dragging && (abs(dx) > viewConfiguration.touchSlop || abs(dy) > viewConfiguration.touchSlop)) {
                    dragging = true
                }
                if (dragging) event.changes.forEach { it.consume() }
            }
        } while (pressed)
        if (dragging) {
            if (abs(dx) > abs(dy)) onFlip() else if (dy < 0) onNext() else onPrevious()
        }
    }
}

@Composable
private fun StudyCard(
    state: StudyUiState,
    onFlip: () -> Unit,
    onSpeak: () -> Unit,
    onToggleFavorite: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val word = state.word
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .cardSwipeGestures(
                onFlip = onFlip,
                onNext = onNext,
                onPrevious = onPrevious
            )
    ) {
        // 多卡片叠加：当前卡片下方露出两张错位卡片，形成卡堆层次
        if (!state.loadingWord && word != null) {
            CardStackLayer(horizontalPadding = 0.dp, offsetX = -5.dp, offsetY = 12.dp, scale = 0.98f, alpha = 0.42f, rotation = -2.2f)
            CardStackLayer(horizontalPadding = 0.dp, offsetX = 4.dp, offsetY = 6.dp, scale = 0.99f, alpha = 0.62f, rotation = 1.1f)
        }
        if (state.loadingWord || word == null) {
            LoadingCard(
                initialized = state.initialized,
                hasFilterResult = word != null
            )
        } else {
            // 换词时卡片做一次淡入 + 轻微放大 + 侧向归位，避免文字生硬跳变
            var cardAppeared by remember(word.id) { mutableStateOf(false) }
            LaunchedEffect(word.id) { cardAppeared = true }
            val cardAlpha by animateFloatAsState(
                targetValue = if (cardAppeared) 1f else 0f,
                animationSpec = tween(durationMillis = 220),
                label = "study-card-alpha"
            )
            val cardScale by animateFloatAsState(
                targetValue = if (cardAppeared) 1f else 0.96f,
                animationSpec = tween(durationMillis = 240),
                label = "study-card-scale"
            )
            FlipCard(
                flipped = state.flipped,
                onFlip = onFlip,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = cardAlpha
                        scaleX = cardScale
                        scaleY = cardScale
                        translationX = (1f - cardAlpha) * 32.dp.toPx()
                        rotationZ = (1f - cardAlpha) * -2.5f
                    },
                front = {
                    CardFace(
                        status = state.wordStatus,
                        isFavorite = state.isFavorite,
                        onToggleFavorite = onToggleFavorite
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(Modifier.weight(1f))
                            SingleLineWord(
                                text = word.word,
                                style = MaterialTheme.typography.displayLarge,
                                color = DuoTextPrimary
                            )
                            if (word.phonetic.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "/${word.phonetic}/",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = DuoTextSecondary
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            IconButton(onClick = onSpeak) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "播放发音",
                                    tint = DuoBlue,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "上下滑动切换单词 · 左右滑动翻面查看释义",
                                style = MaterialTheme.typography.bodySmall,
                                color = DuoTextSecondary
                            )
                        }
                    }
                },
                back = {
                    CardFace(
                        status = state.wordStatus,
                        isFavorite = state.isFavorite,
                        onToggleFavorite = onToggleFavorite
                    ) {
                        BackContent(word = word)
                    }
                }
            )
        }
    }
}

@Composable
private fun CardStackLayer(
    horizontalPadding: Dp,
    offsetX: Dp,
    offsetY: Dp,
    scale: Float,
    alpha: Float,
    rotation: Float
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPadding)
            .graphicsLayer {
                translationX = offsetX.toPx()
                translationY = offsetY.toPx()
                scaleX = scale
                scaleY = scale
                rotationZ = rotation
                this.alpha = alpha
            }
            .clip(RoundedCornerShape(28.dp))
            .background(DuoSurface)
            .border(2.dp, DuoBorder, RoundedCornerShape(28.dp))
    )
}

@Composable
private fun LoadingCard(initialized: Boolean, hasFilterResult: Boolean) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .shadow(6.dp, shape)
            .clip(shape)
            .background(DuoCard)
            .border(2.dp, DuoBorder, shape)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (initialized && !hasFilterResult) {
            Text(
                text = "当前筛选下没有单词",
                style = MaterialTheme.typography.titleMedium,
                color = DuoTextSecondary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "换一个筛选条件试试",
                style = MaterialTheme.typography.bodySmall,
                color = DuoTextSecondary
            )
        } else {
            CircularProgressIndicator(color = DuoGreen)
            Spacer(Modifier.height(14.dp))
            Text(
                text = "正在准备卡片…",
                style = MaterialTheme.typography.titleMedium,
                color = DuoTextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "已内置 CET-4 / CET-6 / PETS 词库，首次启动只需一次",
                style = MaterialTheme.typography.bodySmall,
                color = DuoTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BackContent(word: WordEntity) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = word.word,
            style = MaterialTheme.typography.titleLarge,
            color = DuoTextSecondary
        )
        val pos = word.pos.trim()
        val meaning = word.meaning.trim()
        val meaningText = when {
            pos.isBlank() -> meaning
            meaning.startsWith(pos) -> meaning
            else -> "$pos $meaning"
        }
        Text(
            text = meaningText,
            style = MaterialTheme.typography.bodyLarge,
            color = DuoTextPrimary
        )
        if (word.example.isNotBlank() || word.exampleZh.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "例句",
                    style = MaterialTheme.typography.labelMedium,
                    color = DuoBlue
                )
                if (word.example.isNotBlank()) {
                    Text(
                        text = word.example,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DuoTextPrimary
                    )
                }
                if (word.exampleZh.isNotBlank()) {
                    Text(
                        text = word.exampleZh,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DuoTextSecondary
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "常用搭配",
                style = MaterialTheme.typography.labelMedium,
                color = DuoGreen
            )
            Text(
                text = if (word.phrase.isBlank()) {
                    "暂无搭配"
                } else {
                    listOf(word.phrase, word.phraseZh)
                        .filter { it.isNotBlank() }
                        .joinToString("　")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (word.phrase.isBlank()) DuoTextSecondary else DuoTextPrimary
            )
        }
    }
}

/** 卡片正反两面共用外观：圆角白底 + 描边 + 状态徽章 + 收藏星标。 */
@Composable
private fun CardFace(
    status: Int,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.10f)
            )
            .clip(shape)
            .background(DuoCard)
            .border(
                width = 1.dp,
                color = if (status == StudyStatus.MASTERED) DuoSuccess.copy(alpha = 0.7f) else DuoBorder.copy(alpha = 0.7f),
                shape = shape
            )
            .padding(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(status = status)
            Spacer(Modifier.weight(1f))
            // 收藏后星标轻微放大回弹，强调收藏状态
            val starScale by animateFloatAsState(
                targetValue = if (isFavorite) 1.12f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "favorite-star-scale"
            )
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isFavorite) "取消收藏" else "收藏",
                    tint = if (isFavorite) DuoGold else DuoTextSecondary,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            scaleX = starScale
                            scaleY = starScale
                        }
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun StatusActionRow(
    state: StudyUiState,
    onMark: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DuoButton(
            text = "学习中",
            onClick = { onMark(StudyStatus.LEARNING) },
            modifier = Modifier.weight(1f),
            style = DuoButtonStyle.Learning,
            enabled = state.word != null && state.wordStatus != StudyStatus.LEARNING
        )
        DuoButton(
            text = "已掌握",
            onClick = { onMark(StudyStatus.MASTERED) },
            modifier = Modifier.weight(1f),
            style = DuoButtonStyle.Correct,
            enabled = state.word != null && state.wordStatus != StudyStatus.MASTERED
        )
    }
}

@Composable
private fun RoundIndicator(state: StudyUiState) {
    val filterLabel = when (state.filter) {
        0 -> "未学习"
        1 -> "学习中"
        2 -> "已掌握"
        else -> "全部"
    }
    Text(
        text = "本轮已浏览 ${state.roundViewed} 个词 · 筛选：$filterLabel · 本轮内不重复抽词 · 进度自动保存",
        style = MaterialTheme.typography.bodySmall,
        color = DuoTextSecondary,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}