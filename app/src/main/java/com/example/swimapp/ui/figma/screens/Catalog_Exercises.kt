package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimStyle

@Composable
fun Catalog_Exercises(
	exercises: List<SwimExercise>,
	searchQuery: String,
	selectedStyle: SwimStyle?,
	onSearchChange: (String) -> Unit,
	onStyleChange: (SwimStyle?) -> Unit,
	onSwitchToGuides: () -> Unit,
	onOpenExercise: (Int) -> Unit,
	onNavigateTab: (Int) -> Unit
) {
	val styleChips: List<Pair<String, SwimStyle?>> = listOf(
		"Усі" to null,
		"Дихання" to SwimStyle.BREATHING,
		"Кроль" to SwimStyle.FREESTYLE,
		"Брас" to SwimStyle.BREASTSTROKE,
		"На спині" to SwimStyle.BACKSTROKE
	)

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(color = Color(0xFFFFFFFF))
			.statusBarsPadding()
			.navigationBarsPadding()
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.weight(1f)
				.padding(top = 20.dp)
				.verticalScroll(rememberScrollState())
		) {
			Column(
				modifier = Modifier
					.padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
					.fillMaxWidth()
			) {
				Text(
					text = "Каталог гайдів та вправ",
					color = Color(0xFF0F172A),
					fontSize = 24.sp,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.padding(bottom = 12.dp)
				)

				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.padding(bottom = 12.dp)
						.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(99.dp))
						.clip(RoundedCornerShape(99.dp))
						.fillMaxWidth()
						.background(Color(0xFFFFFFFF))
						.padding(1.dp)
				) {
					Column(
						horizontalAlignment = Alignment.CenterHorizontally,
						modifier = Modifier
							.clip(RoundedCornerShape(99.dp))
							.weight(1f)
							.background(Color(0xFF0066CC))
							.padding(vertical = 10.dp)
					) {
						Text(
							text = "Вправи",
							color = Color(0xFFFFFFFF),
							fontSize = 14.sp,
							fontWeight = FontWeight.Medium
						)
					}
					Column(
						horizontalAlignment = Alignment.CenterHorizontally,
						modifier = Modifier
							.clip(RoundedCornerShape(99.dp))
							.weight(1f)
							.background(Color(0xFFFFFFFF))
							.clickable { onSwitchToGuides() }
							.padding(vertical = 10.dp)
					) {
						Text(
							text = "Навчальні гайди",
							color = Color(0xFF64748B),
							fontSize = 14.sp
						)
					}
				}

				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.padding(bottom = 12.dp)
						.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(99.dp))
						.clip(RoundedCornerShape(99.dp))
						.fillMaxWidth()
						.background(Color(0xFFFFFFFF))
				) {
					Icon(
						imageVector = Icons.Rounded.Search,
						contentDescription = null,
						tint = Color(0xFF64748B),
						modifier = Modifier
							.padding(start = 14.dp, end = 8.dp)
							.size(20.dp)
					)
					TextFieldView(
						placeholder = "Пошук вправи або стилю...",
						value = searchQuery,
						onValueChange = onSearchChange,
						textStyle = TextStyle(
							color = Color(0xFF0F172A),
							fontSize = 14.sp
						),
						modifier = Modifier
							.padding(end = 12.dp)
							.weight(1f)
							.padding(vertical = 13.dp)
					)
				}

				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.padding(bottom = 12.dp)
						.fillMaxWidth()
				) {
					styleChips.forEachIndexed { index, (label, styleValue) ->
						val isSelected = selectedStyle == styleValue
						val isCompact = label == "Усі" || label == "Брас"
						Column(
							horizontalAlignment = Alignment.CenterHorizontally,
							modifier = Modifier
								.padding(end = if (index < styleChips.lastIndex) 5.dp else 0.dp)
								.border(
									width = 1.dp,
									color = if (isSelected) Color(0xFF0066CC) else Color(0xFFE2E8F0),
									shape = RoundedCornerShape(99.dp)
								)
								.clip(RoundedCornerShape(99.dp))
								.then(if (isCompact) Modifier else Modifier.weight(1f))
								.background(
									color = if (isSelected) Color(0xFFEFF6FF) else Color(0xFFFFFFFF),
									shape = RoundedCornerShape(99.dp)
								)
								.clickable { onStyleChange(styleValue) }
								.padding(
									vertical = 7.dp,
									horizontal = if (isCompact) 11.dp else 4.dp
								)
						) {
							Text(
								text = label,
								color = if (isSelected) Color(0xFF0066CC) else Color(0xFF64748B),
								fontSize = 12.sp,
								maxLines = 1
							)
						}
					}
				}

				Column(modifier = Modifier.fillMaxWidth()) {
					if (exercises.isEmpty()) {
						Text(
							text = "Вправ за вашим запитом не знайдено",
							color = Color(0xFF64748B),
							fontSize = 14.sp,
							modifier = Modifier.padding(vertical = 24.dp)
						)
					} else {
						exercises.forEachIndexed { index, exercise ->
							val numberLabel = (index + 1).toString().padStart(2, '0')

							Row(
								verticalAlignment = Alignment.CenterVertically,
								modifier = Modifier
									.padding(bottom = 10.dp)
									.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
									.clip(RoundedCornerShape(14.dp))
									.fillMaxWidth()
									.background(Color(0xFFFFFFFF))
									.clickable { onOpenExercise(exercise.id) }
									.padding(13.dp)
							) {
								Text(
									text = numberLabel,
									color = Color(0xFF0066CC),
									fontSize = 32.sp,
									fontWeight = FontWeight.Medium,
									modifier = Modifier.padding(end = 15.dp)
								)
								Column(
									modifier = Modifier
										.padding(end = 10.dp)
										.weight(1f)
								) {
									Text(
										text = exercise.name,
										color = Color(0xFF0F172A),
										fontSize = 14.sp,
										fontWeight = FontWeight.Bold,
										modifier = Modifier.padding(bottom = 4.dp)
									)
									Text(
										text = exercise.description,
										color = Color(0xFF64748B),
										fontSize = 12.sp,
										lineHeight = 16.sp,
										maxLines = 2,
										modifier = Modifier.padding(bottom = 4.dp)
									)
									Row(
										horizontalArrangement = Arrangement.SpaceBetween,
										verticalAlignment = Alignment.CenterVertically,
										modifier = Modifier.fillMaxWidth()
									) {
										Text(
											text = exercise.style.title,
											color = Color(0xFF0066CC),
											fontSize = 12.sp
										)
										Text(
											text = "${exercise.distanceMeters} м",
											color = Color(0xFF64748B),
											fontSize = 12.sp
										)
									}
								}
								Icon(
									imageVector = Icons.Rounded.KeyboardArrowRight,
									contentDescription = null,
									tint = Color(0xFF94A3B8),
									modifier = Modifier.size(22.dp)
								)
							}
						}
					}
				}
			}
		}

		FigmaBottomBar(selectedTab = 1, onNavigateTab = onNavigateTab)
	}
}