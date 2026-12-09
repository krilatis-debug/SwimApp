package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.example.swimapp.domain.SwimGoal

@Composable
fun Choice_1(
	selectedGoal: SwimGoal,
	onSelectGoal: (SwimGoal) -> Unit,
	onNextClick: () -> Unit
) {
	val goalRows = SwimGoal.entries.chunked(2)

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
				.padding(start = 24.dp, top = 24.dp, end = 24.dp)
				.verticalScroll(rememberScrollState())
		) {
			// Прогрес-бар (крок 1 з 5)
			Row(
				horizontalArrangement = Arrangement.spacedBy(6.dp),
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier
					.padding(bottom = 36.dp)
					.fillMaxWidth()
			) {
				repeat(5) { stepIndex ->
					Box(
						modifier = Modifier
							.clip(shape = RoundedCornerShape(2.dp))
							.height(4.dp)
							.weight(1f)
							.background(
								color = if (stepIndex == 0) Color(0xFF0066CC) else Color(0xFFDCE7F3)
							)
					)
				}
			}

			Text(
				text = "Головна ціль",
				color = Color(0xFF0F172A),
				fontSize = 24.sp,
				fontWeight = FontWeight.Bold,
				modifier = Modifier.padding(bottom = 32.dp)
			)

			// Сітка 2x3 однакових квадратних карток цілей
			Column(
				verticalArrangement = Arrangement.spacedBy(16.dp),
				modifier = Modifier
					.padding(bottom = 40.dp)
					.fillMaxWidth()
			) {
				goalRows.forEach { rowGoals ->
					Row(
						horizontalArrangement = Arrangement.spacedBy(16.dp),
						modifier = Modifier.fillMaxWidth()
					) {
						rowGoals.forEach { goal ->
							val isSelected = selectedGoal == goal
							Column(
								verticalArrangement = Arrangement.SpaceBetween,
								modifier = Modifier
									.weight(1f)
									.aspectRatio(1f)
									.border(
										width = 1.dp,
										color = if (isSelected) Color(0xFF0066CC) else Color(0xFFE2E8F0),
										shape = RoundedCornerShape(14.dp)
									)
									.clip(shape = RoundedCornerShape(14.dp))
									.background(
										color = if (isSelected) Color(0xFFEFF6FF) else Color(0xFFFFFFFF)
									)
									.clickable { onSelectGoal(goal) }
									.padding(17.dp)
							) {
								Text(
									text = goal.code,
									color = Color(0xFF0066CC),
									fontSize = 32.sp
								)
								Text(
									text = goal.title,
									color = if (isSelected) Color(0xFF0066CC) else Color(0xFF0F172A),
									fontSize = 14.sp,
									lineHeight = 18.sp,
									fontWeight = FontWeight.Bold
								)
							}
						}
					}
				}
			}

			// Кнопка Далі
			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier
					.padding(bottom = 28.dp)
					.clip(shape = RoundedCornerShape(100.dp))
					.fillMaxWidth()
					.background(color = Color(0xFF0066CC))
					.clickable { onNextClick() }
					.padding(vertical = 16.dp)
			) {
				Text(
					text = "Далі",
					color = Color(0xFFFFFFFF),
					fontSize = 16.sp,
					fontWeight = FontWeight.SemiBold
				)
			}
		}
	}
}