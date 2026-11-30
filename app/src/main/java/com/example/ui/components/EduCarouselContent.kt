package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.CarouselQuiz
import com.example.model.CarouselSlide
import com.example.model.fromHex
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SuccessEmerald
import kotlinx.coroutines.launch

@Composable
fun EduCarouselContent(
    postId: String,
    slides: List<CarouselSlide>,
    quiz: CarouselQuiz?,
    selectedQuizOption: Int?,
    customImageUri: String?,
    onSelectQuizOption: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPages = slides.size + if (quiz != null) 1 else 0
    if (totalPages == 0) return

    val pagerState = rememberPagerState(pageCount = { totalPages })
    val scope = rememberCoroutineScope()

    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { pageIndex ->
                if (pageIndex < slides.size) {
                    val slide = slides[pageIndex]
                    SlideCard(
                        slide = slide,
                        customImageUri = if (pageIndex == 0) customImageUri else null
                    )
                } else if (quiz != null) {
                    InteractiveQuizSlide(
                        postId = postId,
                        quiz = quiz,
                        selectedOption = selectedQuizOption,
                        onSelectOption = onSelectQuizOption
                    )
                }
            }

            // Slide index badge
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                shape = RoundedCornerShape(50),
                color = Color(0xCC0F172A)
            ) {
                Text(
                    text = "${pagerState.currentPage + 1} / $totalPages",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Slide navigation controls & dot indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    if (pagerState.currentPage > 0) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    }
                },
                enabled = pagerState.currentPage > 0,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous slide"
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(totalPages) { idx ->
                    val isCurrent = pagerState.currentPage == idx
                    val isQuizDot = quiz != null && idx == totalPages - 1
                    val dotColor = when {
                        isCurrent && isQuizDot -> MaterialTheme.colorScheme.tertiary
                        isCurrent -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(if (isCurrent) 20.dp else 7.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            IconButton(
                onClick = {
                    if (pagerState.currentPage < totalPages - 1) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                enabled = pagerState.currentPage < totalPages - 1,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next slide"
                )
            }
        }
    }
}

@Composable
private fun SlideCard(
    slide: CarouselSlide,
    customImageUri: String?
) {
    val accent = Color.fromHex(slide.accentColorHex)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 300.dp)
            .background(
                Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                )
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = slide.stepLabel,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )

        if (customImageUri != null) {
            AsyncImage(
                model = customImageUri,
                contentDescription = slide.heading,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        } else if (slide.imageRes != null) {
            Image(
                painter = painterResource(id = slide.imageRes),
                contentDescription = slide.heading,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        }

        Text(
            text = slide.heading,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = slide.body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!slide.codeSnippet.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0F172A)
            ) {
                Text(
                    text = slide.codeSnippet,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp
                    ),
                    color = Color(0xFFE2E8F0),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (!slide.highlightTip.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = slide.highlightTip,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun InteractiveQuizSlide(
    postId: String,
    quiz: CarouselQuiz,
    selectedOption: Int?,
    onSelectOption: (Int) -> Unit
) {
    val isAnswered = selectedOption != null
    val isCorrect = selectedOption == quiz.correctIndex

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 300.dp)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Quiz,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "INTERACTIVE QUIZ • INSTANT CHECK",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }

        Text(
            text = quiz.question,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        quiz.options.forEachIndexed { index, optionText ->
            val isThisSelected = selectedOption == index
            val isThisCorrect = index == quiz.correctIndex

            val containerColor by animateColorAsState(
                targetValue = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isThisCorrect -> SuccessEmerald.copy(alpha = 0.16f)
                    isThisSelected && !isThisCorrect -> ErrorCoral.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                },
                label = "quizOptionBg"
            )
            val borderColor = when {
                !isAnswered -> MaterialTheme.colorScheme.outline
                isThisCorrect -> SuccessEmerald
                isThisSelected && !isThisCorrect -> ErrorCoral
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectOption(index) }
                    .testTag("carousel_quiz_${postId}_opt_$index"),
                shape = RoundedCornerShape(12.dp),
                color = containerColor,
                border = BorderStroke(1.5.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ('A' + index).toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (isAnswered && (isThisCorrect || isThisSelected)) {
                        Icon(
                            imageVector = if (isThisCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                            contentDescription = if (isThisCorrect) "Correct" else "Incorrect",
                            tint = if (isThisCorrect) SuccessEmerald else ErrorCoral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = isAnswered) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (isCorrect) SuccessEmerald.copy(alpha = 0.14f) else ErrorCoral.copy(alpha = 0.12f),
                border = BorderStroke(
                    1.dp,
                    if (isCorrect) SuccessEmerald.copy(alpha = 0.5f) else ErrorCoral.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (isCorrect) "Correct! +25 XP" else "Not quite — here is why:",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isCorrect) SuccessEmerald else ErrorCoral,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = quiz.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
