package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.example.swimapp.domain.Feeling
import com.example.swimapp.domain.SwimStyle

@Composable
fun Log_Workout_Modal(
	onDismiss: () -> Unit,
	onSaveWorkout: (distanceMeters: Int, style: SwimStyle, feeling: Feeling) -> Unit
) {
	val distanceOptions = listOf(400, 500, 750, 1000)
	val styleOptions = listOf(
		SwimStyle.FREESTYLE,
		SwimStyle.BREASTSTROKE,
		SwimStyle.BACKSTROKE,
		SwimStyle.MEDLEY
	)
	val feelingOptions = listOf(
		Feeling.EASY,
		Feeling.NORMAL,
		Feeling.HARD
	)

	var selectedDistance by remember { mutableIntStateOf(500) }
	var selectedStyle by remember { mutableStateOf(SwimStyle.FREESTYLE) }
	var selectedFeeling by remember { mutableStateOf(Feeling.NORMAL) }

	Box(
		contentAlignment = Alignment.BottomCenter,
		modifier = Modifier
			.fillMaxSize()
			.background(color = Color(0x5C0F172A))
			.clickable(
				interactionSource = remember { MutableInteractionSource() },
				indication = null
			) { onDismiss() }
	) {
		Column(
			modifier = Modifier
				.clip(shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
				.fillMaxWidth()
				.background(color = Color(0xFFFFFFFF))
				.clickable(
					interactionSource = remember { MutableInteractionSource() },
					indication = null
				) { /* блокуємо проклік на фон */ }
				.navigationBarsPadding()
				.padding(top = 12.dp, start = 24.dp, end = 24.dp)
		) {
			// Смужка-індикатор зверху шторки
			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier
					.padding(bottom = 20.dp)
					.fillMaxWidth()
			) {
				Box(
					modifier = Modifier
						.clip(shape = RoundedCornerShape(99.dp))
						.width(32.dp)
						.height(4.dp)
						.background(color = Color(0xFFCBD5E1))
				)
			}

			// Заголовок і хрестик закриття
			Row(
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier
					.padding(bottom = 22.dp)
					.fillMaxWidth()
			) {
				Text(
					text = "Записати тренування",
					color = Color(0xFF0F172A),
					fontSize = 24.sp,
					fontWeight = FontWeight.Bold
				)
				Text(
					text = "×",
					color = Color(0xFF64748B),
					fontSize = 28.sp,
					modifier = Modifier
						.clickable { onDismiss() }
						.padding(horizontal = 4.dp)
				)
			}

			// Вибір дистанції
			Column(
				modifier = Modifier
					.padding(bottom = 22.dp)
					.fillMaxWidth()
			) {
				Text(
					text = "Дистанція",
					color = Color(0xFF0F172A),
					fontSize = 14.sp,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.padding(bottom = 8.dp)
				)
				Row(
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier.fillMaxWidth()
				) {
					distanceOptions.forEach { distance ->
						val isSelected = selectedDistance == distance
						Column(
							horizontalAlignment = Alignment.CenterHorizontally,
							modifier = Modifier
								.border(
									width = 1.dp,
									color = if (isSelected) Color(0xFF0066CC) else Color(0xFFE2E8F0),
									shape = RoundedCornerShape(99.dp)
								)
								.clip(shape = RoundedCornerShape(99.dp))
								.background(
									color = if (isSelected) Color(0xFFEFF6FF) else Color(0xFFFFFFFF)
								)
								.clickable { selectedDistance = distance }
								.padding(vertical = 9.dp, horizontal = 13.dp)
						) {
							Text(
								text = "$distance м",
								color = if (isSelected) Color(0xFF0066CC) else Color(0xFF64748B),
								fontSize = 14.sp,
								fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
							)
						}
					}
				}
			}

			// Вибір стилю плавання
			Column(
				modifier = Modifier
					.padding(bottom = 22.dp)
					.fillMaxWidth()
			) {
				Text(
					text = "Стиль плавання",
					color = Color(0xFF0F172A),
					fontSize = 14.sp,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.padding(bottom = 8.dp)
				)
				Row(
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier.fillMaxWidth()
				) {
					styleOptions.forEach { style ->
						val isSelected = selectedStyle == style
						val isWide = style == SwimStyle.BACKSTROKE || style == SwimStyle.MEDLEY
						Column(
							horizontalAlignment = Alignment.CenterHorizontally,
							modifier = Modifier
								.border(
									width = 1.dp,
									color = if (isSelected) Color(0xFF0066CC) else Color(0xFFE2E8F0),
									shape = RoundedCornerShape(99.dp)
								)
								.clip(shape = RoundedCornerShape(99.dp))
								.then(if (isWide) Modifier.weight(1f) else Modifier)
								.background(
									color = if (isSelected) Color(0xFFEFF6FF) else Color(0xFFFFFFFF)
								)
								.clickable { selectedStyle = style }
								.padding(
									vertical = 9.dp,
									horizontal = if (isWide) 6.dp else 13.dp
								)
						) {
							Text(
								text = style.title,
								color = if (isSelected) Color(0xFF0066CC) else Color(0xFF64748B),
								fontSize = 14.sp,
								maxLines = 1,
								fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
							)
						}
					}
				}
			}

			// Вибір самопочуття
			Column(
				modifier = Modifier
					.padding(bottom = 24.dp)
					.fillMaxWidth()
			) {
				Text(
					text = "Самопочуття",
					color = Color(0xFF0F172A),
					fontSize = 14.sp,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.padding(bottom = 8.dp)
				)
				Row(
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier.fillMaxWidth()
				) {
					feelingOptions.forEach { feeling ->
						val isSelected = selectedFeeling == feeling
						Column(
							horizontalAlignment = Alignment.CenterHorizontally,
							modifier = Modifier
								.border(
									width = 1.dp,
									color = if (isSelected) Color(0xFF0066CC) else Color(0xFFE2E8F0),
									shape = RoundedCornerShape(99.dp)
								)
								.clip(shape = RoundedCornerShape(99.dp))
								.background(
									color = if (isSelected) Color(0xFFEFF6FF) else Color(0xFFFFFFFF)
								)
								.clickable { selectedFeeling = feeling }
								.padding(vertical = 9.dp, horizontal = 13.dp)
						) {
							Text(
								text = feeling.title,
								color = if (isSelected) Color(0xFF0066CC) else Color(0xFF64748B),
								fontSize = 14.sp,
								fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
							)
						}
					}
				}
			}

			// Кнопка збереження
			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier
					.padding(bottom = 24.dp)
					.clip(shape = RoundedCornerShape(99.dp))
					.fillMaxWidth()
					.background(color = Color(0xFF0066CC))
					.clickable {
						onSaveWorkout(selectedDistance, selectedStyle, selectedFeeling)
					}
					.padding(vertical = 16.dp)
			) {
				Text(
					text = "Зберегти в трекер",
					color = Color(0xFFFFFFFF),
					fontSize = 16.sp,
					fontWeight = FontWeight.SemiBold
				)
			}
		}
	}
}