package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.example.swimapp.domain.Difficulty
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle

private data class LevelOption(
	val title: String,
	val subtitle: String,
	val difficulty: Difficulty
)

@Composable
fun Choice_2(
	selectedDifficulty: Difficulty,
	onSelectDifficulty: (Difficulty) -> Unit,
	onBackClick: () -> Unit,
	onNextClick: () -> Unit
) {
	val options = remember {
		listOf(
			LevelOption("Початківець", "Тримаюся на воді, знаю лише основи", Difficulty.BEGINNER),
			LevelOption("Базовий", "Плаваю одним стилем, швидко втомлююсь", Difficulty.BEGINNER),
			LevelOption("Середній", "Впевнено плаваю, але була тривала пауза", Difficulty.INTERMEDIATE),
			LevelOption("Просунутий", "Добре володію технікою, хочу повернути темп", Difficulty.ADVANCED),
			LevelOption("Експерт", "Колишній спортсмен, відновлюю форму", Difficulty.ADVANCED)
		)
	}

	var selectedIndex by remember {
		mutableIntStateOf(
			when (selectedDifficulty) {
				Difficulty.BEGINNER -> 1
				Difficulty.INTERMEDIATE -> 2
				Difficulty.ADVANCED -> 3
			}
		)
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
				.padding(top = 24.dp, end = 24.dp)
				.verticalScroll(rememberScrollState())
		) {
			// Стрілка назад + прогрес-бар (крок 2 з 5)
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
									color = if (stepIndex <= 1) Color(0xFF0066CC) else Color(0xFFDCE7F3)
								)
						)
					}
				}
			}

			Text(
				text = "Рівень підготовки",
				color = Color(0xFF0F172A),
				fontSize = 24.sp,
				fontWeight = FontWeight.Bold,
				modifier = Modifier.padding(bottom = 28.dp, start = 24.dp)
			)

			// 5 карток рівня підготовки
			Column(
				modifier = Modifier
					.padding(bottom = 36.dp, start = 24.dp)
					.fillMaxWidth()
			) {
				options.forEachIndexed { index, option ->
					val isSelected = selectedIndex == index
					Column(
						modifier = Modifier
							.padding(bottom = if (index < options.lastIndex) 12.dp else 0.dp)
							.border(
								width = 1.dp,
								color = if (isSelected) Color(0xFF0066CC) else Color(0xFFE2E8F0),
								shape = RoundedCornerShape(14.dp)
							)
							.clip(shape = RoundedCornerShape(14.dp))
							.fillMaxWidth()
							.background(
								color = if (isSelected) Color(0xFFEFF6FF) else Color(0xFFFFFFFF)
							)
							.clickable {
								selectedIndex = index
								onSelectDifficulty(option.difficulty)
							}
							.padding(vertical = 17.dp, horizontal = 17.dp)
					) {
						Text(
							text = option.title,
							color = if (isSelected) Color(0xFF0066CC) else Color(0xFF0F172A),
							fontSize = 14.sp,
							fontWeight = FontWeight.Bold,
							modifier = Modifier.padding(bottom = 8.dp)
						)
						Text(
							text = option.subtitle,
							color = Color(0xFF64748B),
							fontSize = 12.sp
						)
					}
				}
			}

			// Кнопка Далі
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
					text = "Далі",
					color = Color(0xFFFFFFFF),
					fontSize = 16.sp,
					fontWeight = FontWeight.SemiBold
				)
			}
		}
	}
}