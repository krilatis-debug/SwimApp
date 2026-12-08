package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.example.swimapp.domain.PauseDuration
import kotlin.math.roundToInt

@Composable
fun Choice_4(
	selectedPause: PauseDuration,
	sessionsPerWeek: Int,
	onSelectPause: (PauseDuration) -> Unit,
	onSessionsChange: (Int) -> Unit,
	onBackClick: () -> Unit,
	onNextClick: () -> Unit
) {
	val pauseRows = listOf(
		listOf(PauseDuration.LESS_THAN_MONTH, PauseDuration.ONE_TO_SIX_MONTHS),
		listOf(PauseDuration.OVER_HALF_YEAR, PauseDuration.YEARS)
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
				.padding(top = 24.dp, end = 24.dp)
				.verticalScroll(rememberScrollState())
		) {
			// Стрілка назад + прогрес-бар (крок 4 з 5)
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier
					.padding(bottom = 28.dp, start = 24.dp)
					.fillMaxWidth()
			) {
				Icon(
					imageVector = Icons.Rounded.ArrowBack,
					contentDescription = "Назад",
					tint = Color(0xFF0F172A),
					modifier = Modifier
						.padding(end = 24.dp)
						.size(24.dp)
						.clickable { onBackClick() }
				)
				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier.weight(1f)
				) {
					repeat(5) { stepIndex ->
						Box(
							modifier = Modifier
								.padding(end = if (stepIndex < 4) 6.dp else 0.dp)
								.clip(shape = RoundedCornerShape(2.dp))
								.height(4.dp)
								.weight(1f)
								.background(
									color = if (stepIndex <= 3) Color(0xFF0066CC) else Color(0xFFDCE7F3)
								)
						)
					}
				}
			}

			Text(
				text = "Твій графік",
				color = Color(0xFF0F172A),
				fontSize = 24.sp,
				fontWeight = FontWeight.Bold,
				modifier = Modifier.padding(bottom = 32.dp, start = 24.dp)
			)

			// Тривалість перерви
			Column(
				modifier = Modifier
					.padding(bottom = 36.dp, start = 24.dp)
					.fillMaxWidth()
			) {
				Text(
					text = "Скільки часу ви не плавали?",
					color = Color(0xFF0F172A),
					fontSize = 14.sp,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.padding(bottom = 18.dp)
				)

				pauseRows.forEachIndexed { rowIndex, rowItems ->
					Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier
							.padding(bottom = if (rowIndex == 0) 14.dp else 0.dp)
							.fillMaxWidth()
					) {
						rowItems.forEachIndexed { colIndex, pause ->
							val isSelected = selectedPause == pause
							Row(
								horizontalArrangement = Arrangement.Center,
								verticalAlignment = Alignment.CenterVertically,
								modifier = Modifier
									.padding(end = if (colIndex == 0) 12.dp else 0.dp)
									.border(
										width = 1.dp,
										color = if (isSelected) Color(0xFF0066CC) else Color(0xFFE2E8F0),
										shape = RoundedCornerShape(8.dp)
									)
									.clip(shape = RoundedCornerShape(8.dp))
									.weight(1f)
									.background(
										color = if (isSelected) Color(0xFFEFF6FF) else Color(0xFFFFFFFF)
									)
									.clickable { onSelectPause(pause) }
									.padding(vertical = 14.dp, horizontal = 8.dp)
							) {
								if (isSelected) {
									Icon(
										imageVector = Icons.Rounded.CheckCircle,
										contentDescription = null,
										tint = Color(0xFF0066CC),
										modifier = Modifier
											.padding(end = 6.dp)
											.size(18.dp)
									)
								}
								Text(
									text = pause.title,
									color = if (isSelected) Color(0xFF0066CC) else Color(0xFF0F172A),
									fontSize = 13.sp,
									fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
									maxLines = 1
								)
							}
						}
					}
				}
			}

			// Частота занять на тиждень (слайдер)
			Column(
				modifier = Modifier
					.padding(bottom = 80.dp, start = 24.dp)
					.fillMaxWidth()
			) {
				Row(
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.padding(bottom = 12.dp)
						.fillMaxWidth()
				) {
					Text(
						text = "Скільки разів на тиждень плануєте заняття?",
						color = Color(0xFF0F172A),
						fontSize = 14.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.weight(1f)
					)
					Text(
						text = "$sessionsPerWeek / тиж",
						color = Color(0xFF0066CC),
						fontSize = 14.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.padding(start = 8.dp)
					)
				}

				Slider(
					value = sessionsPerWeek.coerceIn(1, 7).toFloat(),
					onValueChange = { onSessionsChange(it.roundToInt()) },
					valueRange = 1f..7f,
					steps = 5,
					colors = SliderDefaults.colors(
						thumbColor = Color(0xFF0066CC),
						activeTrackColor = Color(0xFF0066CC),
						inactiveTrackColor = Color(0xFFDCE7F3),
						activeTickColor = Color.Transparent,
						inactiveTickColor = Color.Transparent
					),
					modifier = Modifier.fillMaxWidth()
				)

				Row(
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier.fillMaxWidth()
				) {
					Text(
						text = "1-2 рази",
						color = if (sessionsPerWeek <= 2) Color(0xFF0066CC) else Color(0xFF0F172A),
						fontSize = 12.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.clickable { onSessionsChange(2) }
					)
					Text(
						text = "3-4 рази",
						color = if (sessionsPerWeek in 3..4) Color(0xFF0066CC) else Color(0xFF0F172A),
						fontSize = 12.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.clickable { onSessionsChange(3) }
					)
					Text(
						text = "Щодня",
						color = if (sessionsPerWeek >= 5) Color(0xFF0066CC) else Color(0xFF0F172A),
						fontSize = 12.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.clickable { onSessionsChange(6) }
					)
				}
			}

			// Кнопка Сформувати план
			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier
					.padding(bottom = 28.dp, start = 24.dp)
					.clip(shape = RoundedCornerShape(100.dp))
					.fillMaxWidth()
					.background(color = Color(0xFF0066CC))
					.clickable { onNextClick() }
					.padding(vertical = 16.dp)
			) {
				Text(
					text = "Сформувати план",
					color = Color(0xFFFFFFFF),
					fontSize = 16.sp,
					fontWeight = FontWeight.SemiBold
				)
			}
		}
	}
}