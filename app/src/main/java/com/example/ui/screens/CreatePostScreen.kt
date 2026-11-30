package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.PostFormat
import com.example.model.TopicCategory

@Composable
fun CreatePostScreen(
    onPublishPost: (
        title: String,
        caption: String,
        category: TopicCategory,
        format: PostFormat,
        tagsRaw: String,
        customImageUri: String?,
        quizQuestion: String,
        quizOptionA: String,
        quizOptionB: String,
        quizCorrectIndex: Int,
        videoFormula: String,
        videoTakeaway: String,
        hotspotLabel: String,
        hotspotDefinition: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFormat by remember { mutableStateOf(PostFormat.EDU_CAROUSEL) }
    var selectedCategory by remember { mutableStateOf(TopicCategory.CODING) }
    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var tagsRaw by remember { mutableStateOf("StudyNotes, MentalModels") }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }

    // Format-specific fields
    var quizQuestion by remember { mutableStateOf("") }
    var quizOptionA by remember { mutableStateOf("") }
    var quizOptionB by remember { mutableStateOf("") }
    var quizCorrectIndex by remember { mutableIntStateOf(0) }

    var videoFormula by remember { mutableStateOf("") }
    var videoTakeaway by remember { mutableStateOf("") }

    var hotspotLabel by remember { mutableStateOf("") }
    var hotspotDefinition by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedImageUri = uri
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Create Study Post",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Turn complex ideas into visual carousels, bite-sized reels, or interactive diagrams.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Post Format Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Post Format", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PostFormat.entries.forEach { format ->
                        FilterChip(
                            selected = selectedFormat == format,
                            onClick = { selectedFormat = format },
                            label = {
                                Text(
                                    text = when (format) {
                                        PostFormat.EDU_CAROUSEL -> "Carousel"
                                        PostFormat.BITE_SIZED_VIDEO -> "Reel Video"
                                        PostFormat.ANNOTATED_DIAGRAM -> "Diagram"
                                    }
                                )
                            },
                            leadingIcon = if (selectedFormat == format) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.testTag("create_format_${format.name}")
                        )
                    }
                }
            }

            // Topic Category Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Topic", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopicCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Lesson Title *") },
                placeholder = { Text("e.g. How Dijkstra's Algorithm Finds Shortest Paths") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_title_input")
            )

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Summary / Explanation *") },
                placeholder = { Text("Explain the core intuition in 1-2 clear sentences…") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_caption_input")
            )

            OutlinedTextField(
                value = tagsRaw,
                onValueChange = { tagsRaw = it },
                label = { Text("Topic Tags (comma-separated)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Zero-permission Android Photo Picker
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Visual Media (Optional)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (pickedImageUri == null) "Choose Image" else "Change Image")
                        }
                    }

                    if (pickedImageUri != null) {
                        Box {
                            AsyncImage(
                                model = pickedImageUri,
                                contentDescription = "Selected post media",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            IconButton(
                                onClick = { pickedImageUri = null },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove image")
                            }
                        }
                    } else {
                        Text(
                            text = "If no photo is selected, StudyGram pairs your post with curated ${selectedCategory.label} artwork.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Format-specific interactive configuration
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedFormat) {
                        PostFormat.EDU_CAROUSEL -> {
                            Text(
                                text = "Final Slide Interactive Quiz",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = quizQuestion,
                                onValueChange = { quizQuestion = it },
                                label = { Text("Quiz Question") },
                                placeholder = { Text("e.g. What data structure powers Dijkstra's greedy step?") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RadioButton(
                                    selected = quizCorrectIndex == 0,
                                    onClick = { quizCorrectIndex = 0 }
                                )
                                OutlinedTextField(
                                    value = quizOptionA,
                                    onValueChange = { quizOptionA = it },
                                    label = { Text("Option A") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RadioButton(
                                    selected = quizCorrectIndex == 1,
                                    onClick = { quizCorrectIndex = 1 }
                                )
                                OutlinedTextField(
                                    value = quizOptionB,
                                    onValueChange = { quizOptionB = it },
                                    label = { Text("Option B") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        PostFormat.BITE_SIZED_VIDEO -> {
                            Text(
                                text = "Key Takeaways & Formula Notes Drawer",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = videoFormula,
                                onValueChange = { videoFormula = it },
                                label = { Text("Code / Formula Snippet") },
                                placeholder = { Text("e.g. E = h · f") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = videoTakeaway,
                                onValueChange = { videoTakeaway = it },
                                label = { Text("Key Takeaway Bullet") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        PostFormat.ANNOTATED_DIAGRAM -> {
                            Text(
                                text = "Interactive Diagram Hotspot Pin",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = hotspotLabel,
                                onValueChange = { hotspotLabel = it },
                                label = { Text("Pin 1 Title") },
                                placeholder = { Text("e.g. Control Center") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = hotspotDefinition,
                                onValueChange = { hotspotDefinition = it },
                                label = { Text("Pin 1 Definition") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onPublishPost(
                        title,
                        caption,
                        selectedCategory,
                        selectedFormat,
                        tagsRaw,
                        pickedImageUri?.toString(),
                        quizQuestion,
                        quizOptionA,
                        quizOptionB,
                        quizCorrectIndex,
                        videoFormula,
                        videoTakeaway,
                        hotspotLabel,
                        hotspotDefinition
                    )
                },
                enabled = title.isNotBlank() && caption.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_post_btn")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Publish to Feed (+40 XP)")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
