package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.example.swimapp.domain.UserProfile
import com.skydoves.landscapist.*
import com.skydoves.landscapist.coil3.*

@Composable
fun Ending(
	profile: UserProfile,
	onBackClick: () -> Unit,
	onFinishClick: () -> Unit
) {
	val starterDistance = (((500.0 * profile.pauseDuration.distanceMultiplier) / 50.0).toInt() * 50)
		.coerceAtLeast(250)
	val sessionsWord = if (profile.sessionsPerWeek in 1..4) "тренування" else "тренувань"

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
			// Стрілка назад + прогрес-бар (крок 5 з 5)
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier
					.padding(bottom = 28.dp, start = 24.dp)
					.fillMaxWidth()
			) {
				CoilImage(
					imageModel = { "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/hAZ1qD9Xkn/20efpy4e_expires_30_days.png" },
					imageOptions = ImageOptions(contentScale = ContentScale.Crop),
					modifier = Modifier
						.padding(end = 24.dp)
						.width(24.dp)
						.height(24.dp)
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
								.background(color = Color(0xFF0066CC))
						)
					}
				}
			}

			Text(
				text = "Твій персональний план готовий!",
				color = Color(0xFF0F172A),
				fontSize = 24.sp,
				lineHeight = 30.sp,
				fontWeight = FontWeight.Bold,
				modifier = Modifier.padding(bottom = 12.dp, start = 24.dp)
			)

			Text(
				text = "Базується на твоїх відповідях",
				color = Color(0xFF64748B),
				fontSize = 14.sp,
				modifier = Modifier.padding(bottom = 28.dp, start = 24.dp)
			)

			// Синя картка підсумку
			Column(
				modifier = Modifier
					.padding(bottom = 28.dp, start = 24.dp)
					.border(
						width = 1.dp,
						color = Color(0xFF0066CC),
						shape = RoundedCornerShape(14.dp)
					)
					.clip(shape = RoundedCornerShape(14.dp))
					.fillMaxWidth()
					.background(color = Color(0xFFEFF6FF))
					.padding(vertical = 32.dp, horizontal = 22.dp)
			) {
				Text(
					text = "🔥 Тиждень 1.",
					color = Color(0xFF0066CC),
					fontSize = 22.sp,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.padding(bottom = 12.dp)
				)
				Text(
					text = "${profile.goal.title}.",
					color = Color(0xFF0F172A),
					fontSize = 22.sp,
					lineHeight = 28.sp,
					fontWeight = FontWeight.SemiBold,
					modifier = Modifier.padding(bottom = 14.dp)
				)
				Text(
					text = "Дистанція: ${starterDistance}м • Басейн ${profile.poolLengthMeters} м",
					color = Color(0xFF64748B),
					fontSize = 14.sp,
					modifier = Modifier.padding(bottom = 18.dp)
				)
				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier.fillMaxWidth()
				) {
					Column(
						modifier = Modifier
							.padding(end = 8.dp)
							.border(
								width = 1.dp,
								color = Color(0xFFE2E8F0),
								shape = RoundedCornerShape(12.dp)
							)
							.clip(shape = RoundedCornerShape(12.dp))
							.background(color = Color(0xFFFFFFFF))
							.padding(vertical = 8.dp, horizontal = 10.dp)
					) {
						Text(
							text = "${profile.difficulty.title} рівень",
							color = Color(0xFF0F172A),
							fontSize = 12.sp,
							fontWeight = FontWeight.Bold
						)
					}
					Column(
						horizontalAlignment = Alignment.CenterHorizontally,
						modifier = Modifier
							.border(
								width = 1.dp,
								color = Color(0xFFE2E8F0),
								shape = RoundedCornerShape(12.dp)
							)
							.clip(shape = RoundedCornerShape(12.dp))
							.weight(1f)
							.background(color = Color(0xFFFFFFFF))
							.padding(vertical = 8.dp, horizontal = 6.dp)
					) {
						Text(
							text = "${profile.sessionsPerWeek} $sessionsWord/тиждень",
							color = Color(0xFF0F172A),
							fontSize = 12.sp,
							fontWeight = FontWeight.Bold,
							maxLines = 1
						)
					}
				}
			}

			Text(
				text = "План автоматично адаптуватиметься щотижня залежно від твоїх результатів.",
				color = Color(0xFF64748B),
				fontSize = 14.sp,
				lineHeight = 20.sp,
				modifier = Modifier.padding(bottom = 48.dp, start = 24.dp)
			)

			// Кнопка Перейти до тренувань
			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier
					.padding(bottom = 28.dp, start = 24.dp)
					.clip(shape = RoundedCornerShape(100.dp))
					.fillMaxWidth()
					.background(color = Color(0xFF0066CC))
					.clickable { onFinishClick() }
					.padding(vertical = 16.dp)
			) {
				Text(
					text = "Перейти до тренувань",
					color = Color(0xFFFFFFFF),
					fontSize = 16.sp,
					fontWeight = FontWeight.SemiBold
				)
			}
		}
	}
}