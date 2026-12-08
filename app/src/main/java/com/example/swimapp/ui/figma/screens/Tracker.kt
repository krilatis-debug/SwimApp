package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.example.swimapp.domain.Feeling
import com.example.swimapp.ui.screens.SwimAppUiState

@Composable
fun Tracker(
	uiState: SwimAppUiState,
	onOpenLogModal: () -> Unit,
	onNavigateTab: (Int) -> Unit
) {
	val logs = uiState.workoutLogs
	val totalDistance = logs.sumOf { it.distanceMeters }
	val formattedDistance = remember(totalDistance) {
		totalDistance.toString()
			.reversed()
			.chunked(3)
			.joinToString(" ")
			.reversed() + " м"
	}

	val completedPlanCount = uiState.weeklyPlan.count { it.isCompleted }
	val recoveryPercent = if (uiState.weeklyPlan.isNotEmpty()) {
		((completedPlanCount.toFloat() / uiState.weeklyPlan.size) * 100).toInt()
	} else {
		(logs.size * 15).coerceAtMost(100)
	}

	val streakWeeks = ((logs.size / 3) + 1).coerceAtLeast(1)
	val weekDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд")
	val activeDays = remember(logs) {
		val matched = weekDays.filter { day ->
			logs.any { it.dateLabel.contains(day, ignoreCase = true) }
		}.toSet()
		matched.ifEmpty {
			weekDays.take(logs.size.coerceIn(0, 7)).toSet()
		}
	}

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
				// Заголовок і кнопка + Запис
				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.padding(bottom = 16.dp)
						.fillMaxWidth()
				) {
					Text(
						text = "Трекер тренувань і звичок",
						color = Color(0xFF0F172A),
						fontSize = 24.sp,
						lineHeight = 30.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier
							.padding(end = 12.dp)
							.weight(1f)
					)
					Column(
						modifier = Modifier
							.clip(shape = RoundedCornerShape(99.dp))
							.background(color = Color(0xFF0066CC))
							.clickable { onOpenLogModal() }
							.padding(vertical = 8.dp, horizontal = 14.dp)
					) {
						Text(
							text = "+ Запис",
							color = Color(0xFFFFFFFF),
							fontSize = 12.sp,
							fontWeight = FontWeight.SemiBold
						)
					}
				}

				// Синя картка серії та днів тижня
				Column(
					modifier = Modifier
						.padding(bottom = 16.dp)
						.border(
							width = 1.dp,
							color = Color(0xFF0066CC),
							shape = RoundedCornerShape(14.dp)
						)
						.clip(shape = RoundedCornerShape(14.dp))
						.fillMaxWidth()
						.background(color = Color(0xFFEFF6FF))
						.padding(vertical = 17.dp, horizontal = 17.dp)
				) {
					Text(
						text = "Серія: $streakWeeks тижні поспіль",
						color = Color(0xFF0F172A),
						fontSize = 18.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.padding(bottom = 8.dp)
					)
					Text(
						text = "Кожен заплив наближає до мети",
						color = Color(0xFF64748B),
						fontSize = 12.sp,
						modifier = Modifier.padding(bottom = 12.dp)
					)
					Row(
						horizontalArrangement = Arrangement.spacedBy(8.dp),
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier.fillMaxWidth()
					) {
						weekDays.forEach { day ->
							val isActive = day in activeDays
							Column(
								horizontalAlignment = Alignment.CenterHorizontally,
								modifier = Modifier
									.clip(shape = RoundedCornerShape(99.dp))
									.weight(1f)
									.background(
										color = if (isActive) Color(0xFF0066CC) else Color(0xFFFFFFFF)
									)
									.padding(vertical = 8.dp)
							) {
								Text(
									text = day,
									color = if (isActive) Color(0xFFFFFFFF) else Color(0xFF64748B),
									fontSize = 12.sp,
									fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal
								)
							}
						}
					}
				}

				// 3 колонки статистики
				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.padding(bottom = 20.dp)
						.fillMaxWidth()
				) {
					Column(
						modifier = Modifier
							.padding(end = 8.dp)
							.weight(1f)
					) {
						Text(
							text = formattedDistance,
							color = Color(0xFF0066CC),
							fontSize = 22.sp,
							fontWeight = FontWeight.Bold,
							modifier = Modifier.padding(bottom = 4.dp)
						)
						Text(
							text = "Дистанція",
							color = Color(0xFF64748B),
							fontSize = 12.sp
						)
					}
					Column(
						modifier = Modifier
							.padding(end = 9.dp)
							.weight(1f)
					) {
						Text(
							text = logs.size.toString(),
							color = Color(0xFF0066CC),
							fontSize = 22.sp,
							fontWeight = FontWeight.Bold,
							modifier = Modifier.padding(bottom = 4.dp)
						)
						Text(
							text = "Тренувань",
							color = Color(0xFF64748B),
							fontSize = 12.sp
						)
					}
					Column(modifier = Modifier.weight(1f)) {
						Text(
							text = "$recoveryPercent%",
							color = Color(0xFF0066CC),
							fontSize = 22.sp,
							fontWeight = FontWeight.Bold,
							modifier = Modifier.padding(bottom = 4.dp)
						)
						Text(
							text = "Відновлення",
							color = Color(0xFF64748B),
							fontSize = 12.sp
						)
					}
				}

				// Історія занять
				Column(modifier = Modifier.fillMaxWidth()) {
					Text(
						text = "Історія занять",
						color = Color(0xFF0F172A),
						fontSize = 18.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.padding(bottom = 12.dp)
					)

					if (logs.isEmpty()) {
						Text(
							text = "Поки немає записаних тренувань. Натисніть «+ Запис», щоб додати перший заплив.",
							color = Color(0xFF64748B),
							fontSize = 14.sp,
							lineHeight = 20.sp,
							modifier = Modifier.padding(vertical = 12.dp)
						)
					} else {
						logs.forEach { log ->
							val (badgeBg, badgeText) = when (log.feeling) {
								Feeling.EASY -> Color(0xFFF0FDF4) to Color(0xFF15803D)
								Feeling.NORMAL -> Color(0xFFEFF6FF) to Color(0xFF0066CC)
								Feeling.HARD -> Color(0xFFFEF2F2) to Color(0xFFDC2626)
							}

							Column(
								modifier = Modifier
									.padding(bottom = 12.dp)
									.border(
										width = 1.dp,
										color = Color(0xFFE2E8F0),
										shape = RoundedCornerShape(14.dp)
									)
									.clip(shape = RoundedCornerShape(14.dp))
									.fillMaxWidth()
									.background(color = Color(0xFFFFFFFF))
									.padding(vertical = 17.dp, horizontal = 17.dp)
							) {
								Text(
									text = log.dateLabel,
									color = Color(0xFF64748B),
									fontSize = 12.sp,
									modifier = Modifier.padding(bottom = 8.dp)
								)
								Text(
									text = log.title,
									color = Color(0xFF0F172A),
									fontSize = 16.sp,
									fontWeight = FontWeight.Bold,
									modifier = Modifier.padding(bottom = 8.dp)
								)
								Row(
									horizontalArrangement = Arrangement.SpaceBetween,
									verticalAlignment = Alignment.CenterVertically,
									modifier = Modifier.fillMaxWidth()
								) {
									Text(
										text = "${log.distanceMeters} м • ${log.durationMinutes} хв",
										color = Color(0xFF64748B),
										fontSize = 14.sp
									)
									Column(
										modifier = Modifier
											.clip(shape = RoundedCornerShape(99.dp))
											.background(color = badgeBg)
											.padding(vertical = 6.dp, horizontal = 12.dp)
									) {
										Text(
											text = log.feeling.title,
											color = badgeText,
											fontSize = 12.sp,
											fontWeight = FontWeight.Medium
										)
									}
								}
							}
						}
					}
				}
			}
		}

		// Закріплена нижня панель навігації
		FigmaBottomBar(selectedTab = 2, onNavigateTab = onNavigateTab)
	}
}