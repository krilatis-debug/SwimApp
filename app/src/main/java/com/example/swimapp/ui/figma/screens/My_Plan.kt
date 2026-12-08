package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.example.swimapp.domain.PlannedWorkout
import com.example.swimapp.ui.screens.SwimAppUiState

@Composable
fun My_Plan(
	uiState: SwimAppUiState,
	onToggleWorkout: (PlannedWorkout) -> Unit,
	onOpenExercise: (Int) -> Unit,
	onRefresh: () -> Unit,
	onNavigateTab: (Int) -> Unit
) {
	val plan = uiState.weeklyPlan
	val completedCount = plan.count { it.isCompleted }
	val firstUncompletedIndex = plan.indexOfFirst { !it.isCompleted }
	val progress = if (plan.isNotEmpty()) completedCount.toFloat() / plan.size else 0f
	val poolLength = uiState.userProfile?.poolLengthMeters ?: 25
	val difficultyTitle = uiState.userProfile?.difficulty?.title ?: "Базовий"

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
				Row(
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.padding(bottom = 24.dp)
						.fillMaxWidth()
				) {
					Text(
						text = "Мій план",
						color = Color(0xFF0F172A),
						fontSize = 24.sp,
						fontWeight = FontWeight.Bold
					)
					Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier
							.clip(shape = RoundedCornerShape(99.dp))
							.background(
								color = if (uiState.isOnline) Color(0xFFF0FDF4) else Color(0xFFEFF6FF),
								shape = RoundedCornerShape(99.dp)
							)
							.clickable { onRefresh() }
							.padding(vertical = 6.dp, horizontal = 10.dp)
					) {
						Box(
							modifier = Modifier
								.padding(end = 6.dp)
								.size(7.dp)
								.clip(CircleShape)
								.background(
									color = if (uiState.isOnline) Color(0xFF15803D) else Color(0xFF0066CC)
								)
						)
						Text(
							text = if (uiState.isOnline) "Firebase: Онлайн" else "Офлайн кеш",
							color = if (uiState.isOnline) Color(0xFF15803D) else Color(0xFF0066CC),
							fontSize = 11.sp,
							fontWeight = FontWeight.Medium
						)
					}
				}

				// Синя картка тижневого прогресу
				Column(
					modifier = Modifier
						.padding(bottom = 24.dp)
						.border(
							width = 1.dp,
							color = Color(0xFF0066CC),
							shape = RoundedCornerShape(14.dp)
						)
						.clip(shape = RoundedCornerShape(14.dp))
						.fillMaxWidth()
						.background(
							color = Color(0xFFEFF6FF),
							shape = RoundedCornerShape(14.dp)
						)
						.padding(top = 17.dp, bottom = 17.dp, end = 17.dp)
				) {
					Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier
							.padding(bottom = 12.dp, start = 17.dp)
							.fillMaxWidth()
					) {
						Box(
							contentAlignment = Alignment.Center,
							modifier = Modifier
								.padding(end = 12.dp)
								.clip(RoundedCornerShape(10.dp))
								.size(36.dp)
								.background(Color.White)
						) {
							Icon(
								imageVector = Icons.Rounded.Star,
								contentDescription = null,
								tint = Color(0xFF0066CC),
								modifier = Modifier.size(20.dp)
							)
						}
						Text(
							text = "Тиждень 1. Відновлення дихання",
							color = Color(0xFF0F172A),
							fontSize = 20.sp,
							lineHeight = 25.sp,
							fontWeight = FontWeight.Bold,
							modifier = Modifier.weight(1f)
						)
					}
					Text(
						text = "$completedCount з ${plan.size} тренувань",
						color = Color(0xFF0066CC),
						fontSize = 14.sp,
						fontWeight = FontWeight.Medium,
						modifier = Modifier.padding(bottom = 11.dp, start = 17.dp)
					)
					Box(
						modifier = Modifier
							.padding(bottom = 12.dp, start = 17.dp)
							.clip(shape = RoundedCornerShape(4.dp))
							.fillMaxWidth()
							.height(6.dp)
							.background(color = Color(0xFFDBEAFE))
					) {
						Box(
							modifier = Modifier
								.clip(shape = RoundedCornerShape(4.dp))
								.fillMaxWidth(progress.coerceIn(0.04f, 1f))
								.height(6.dp)
								.background(color = Color(0xFF0066CC))
						)
					}
					Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier
							.padding(start = 17.dp)
							.fillMaxWidth()
					) {
						Column(
							modifier = Modifier
								.padding(end = 8.dp)
								.clip(shape = RoundedCornerShape(99.dp))
								.background(color = Color(0xFFFFFFFF))
								.padding(vertical = 5.dp, horizontal = 12.dp)
						) {
							Text(
								text = "Басейн $poolLength м",
								color = Color(0xFF0066CC),
								fontSize = 12.sp
							)
						}
						Column(
							modifier = Modifier
								.clip(shape = RoundedCornerShape(99.dp))
								.background(color = Color(0xFFFFFFFF))
								.padding(vertical = 5.dp, horizontal = 12.dp)
						) {
							Text(
								text = "$difficultyTitle рівень",
								color = Color(0xFF0066CC),
								fontSize = 12.sp
							)
						}
					}
				}

				// Список тренувань на тиждень
				Column(modifier = Modifier.fillMaxWidth()) {
					Text(
						text = "Програма на тиждень",
						color = Color(0xFF0F172A),
						fontSize = 18.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.padding(bottom = 12.dp)
					)

					plan.forEachIndexed { index, workout ->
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
								.clickable { onOpenExercise(workout.exerciseId) }
								.padding(top = 17.dp, bottom = 17.dp, end = 17.dp)
						) {
							Text(
								text = "0${workout.orderNumber} • ${workout.title}",
								color = Color(0xFF0F172A),
								fontSize = 16.sp,
								fontWeight = FontWeight.Bold,
								modifier = Modifier.padding(bottom = 12.dp, start = 17.dp)
							)
							Row(
								horizontalArrangement = Arrangement.SpaceBetween,
								verticalAlignment = Alignment.CenterVertically,
								modifier = Modifier
									.padding(start = 17.dp)
									.fillMaxWidth()
							) {
								Text(
									text = "${workout.targetDistanceMeters} м • ${workout.durationMinutes} хв",
									color = Color(0xFF64748B),
									fontSize = 14.sp
								)

								when {
									workout.isCompleted -> {
										Column(
											modifier = Modifier
												.clip(shape = RoundedCornerShape(99.dp))
												.background(color = Color(0xFFF0FDF4))
												.clickable { onToggleWorkout(workout) }
												.padding(vertical = 6.dp, horizontal = 12.dp)
										) {
											Text(
												text = "Виконано",
												color = Color(0xFF15803D),
												fontSize = 12.sp,
												fontWeight = FontWeight.Medium
											)
										}
									}

									index == firstUncompletedIndex -> {
										Column(
											modifier = Modifier
												.clip(shape = RoundedCornerShape(99.dp))
												.background(color = Color(0xFF0066CC))
												.clickable { onToggleWorkout(workout) }
												.padding(vertical = 6.dp, horizontal = 12.dp)
										) {
											Text(
												text = "Розпочати",
												color = Color(0xFFFFFFFF),
												fontSize = 12.sp,
												fontWeight = FontWeight.Medium
											)
										}
									}

									else -> {
										Column(
											modifier = Modifier
												.border(
													width = 1.dp,
													color = Color(0xFFE2E8F0),
													shape = RoundedCornerShape(99.dp)
												)
												.clip(shape = RoundedCornerShape(99.dp))
												.background(color = Color(0xFFFFFFFF))
												.clickable { onToggleWorkout(workout) }
												.padding(vertical = 7.dp, horizontal = 13.dp)
										) {
											Text(
												text = "Заплановано",
												color = Color(0xFF64748B),
												fontSize = 12.sp
											)
										}
									}
								}
							}
						}
					}
				}
			}
		}

		// Закріплена нижня панель навігації
		FigmaBottomBar(selectedTab = 0, onNavigateTab = onNavigateTab)
	}
}