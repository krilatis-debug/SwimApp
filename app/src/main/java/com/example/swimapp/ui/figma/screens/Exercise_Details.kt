package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.example.swimapp.domain.SwimExercise

@Composable
fun Exercise_Details(
	exercise: SwimExercise,
	poolLengthMeters: Int,
	onBackClick: () -> Unit,
	onCompleteExercise: (SwimExercise) -> Unit
) {
	val (parsedSteps, commonMistakes) = remember(exercise.techniqueTips) {
		val mistakeRegex = Regex("""(?i)\bтипові\s+помилки\s*:\s*(.+)$""", RegexOption.DOT_MATCHES_ALL)
		val match = mistakeRegex.find(exercise.techniqueTips)
		val stepsSource = if (match != null) {
			exercise.techniqueTips.substring(0, match.range.first).trim()
		} else {
			exercise.techniqueTips.trim()
		}
		val mistakesText = match?.groupValues?.get(1)?.trim()?.trimEnd('.')?.takeIf { it.isNotBlank() }

		val parts = stepsSource
			.split(Regex("""\r?\n+|(?<=[.!?;])\s+(?=\d+[\.\)]\s*)"""))
			.map { line ->
				line.trim()
					.replace(Regex("""^\d+[\.\)]\s*"""), "")
					.trimEnd('.')
					.trim()
			}
			.filter { it.isNotBlank() && !it.matches(Regex("""^\d+$""")) }

		val finalSteps = if (parts.isNotEmpty()) parts else listOf(stepsSource)
		finalSteps to mistakesText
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
				.padding(top = 20.dp, bottom = 24.dp, start = 24.dp, end = 24.dp)
				.verticalScroll(rememberScrollState())
		) {
			Column(
				modifier = Modifier
					.padding(bottom = 20.dp)
					.fillMaxWidth()
			) {
				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.padding(bottom = 16.dp)
						.clickable { onBackClick() }
				) {
					Text(
						text = "←",
						color = Color(0xFF0066CC),
						fontSize = 24.sp,
						modifier = Modifier.padding(end = 12.dp)
					)
					Text(
						text = "Деталі вправи",
						color = Color(0xFF0F172A),
						fontSize = 18.sp,
						fontWeight = FontWeight.Bold
					)
				}

				// Векторний банер вправи без зовнішніх посилань
				Box(
					modifier = Modifier
						.padding(bottom = 16.dp)
						.clip(RoundedCornerShape(14.dp))
						.height(168.dp)
						.fillMaxWidth()
						.background(
							brush = Brush.linearGradient(
								colors = listOf(Color(0xFF0066CC), Color(0xFF0EA5E9))
							)
						)
				) {
					Canvas(modifier = Modifier.fillMaxSize()) {
						val w = size.width
						val h = size.height
						drawCircle(
							color = Color.White.copy(alpha = 0.08f),
							radius = h * 0.7f,
							center = Offset(w * 0.85f, h * 0.25f)
						)
						val wavePath = Path().apply {
							moveTo(0f, h * 0.72f)
							quadraticTo(w * 0.25f, h * 0.58f, w * 0.5f, h * 0.72f)
							quadraticTo(w * 0.75f, h * 0.86f, w, h * 0.72f)
						}
						drawPath(
							path = wavePath,
							color = Color.White.copy(alpha = 0.25f),
							style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
						)
					}
					Column(
						verticalArrangement = Arrangement.SpaceBetween,
						modifier = Modifier
							.fillMaxSize()
							.padding(18.dp)
					) {
						Surface(
							shape = RoundedCornerShape(99.dp),
							color = Color.White.copy(alpha = 0.2f)
						) {
							Text(
								text = exercise.style.title.uppercase(),
								color = Color.White,
								fontSize = 11.sp,
								fontWeight = FontWeight.Bold,
								modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
							)
						}
						Text(
							text = "${exercise.distanceMeters} м • ${exercise.durationMinutes} хв",
							color = Color.White,
							fontSize = 16.sp,
							fontWeight = FontWeight.SemiBold
						)
					}
				}

				Column(
					modifier = Modifier
						.padding(bottom = 16.dp)
						.fillMaxWidth()
				) {
					Text(
						text = exercise.name,
						color = Color(0xFF0F172A),
						fontSize = 24.sp,
						lineHeight = 30.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.padding(bottom = 8.dp)
					)
					Text(
						text = "${exercise.style.title} • ${exercise.difficulty.title}",
						color = Color(0xFF0066CC),
						fontSize = 12.sp
					)
				}

				Column(
					modifier = Modifier
						.padding(bottom = 16.dp)
						.fillMaxWidth()
				) {
					Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier
							.padding(bottom = 8.dp)
							.fillMaxWidth()
					) {
						Column(
							modifier = Modifier
								.padding(end = 8.dp)
								.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
								.clip(RoundedCornerShape(14.dp))
								.weight(1f)
								.background(Color(0xFFF8FAFC))
								.padding(13.dp)
						) {
							Text("Дистанція", color = Color(0xFF64748B), fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
							Text("${exercise.distanceMeters} м", color = Color(0xFF0F172A), fontSize = 14.sp, fontWeight = FontWeight.Medium)
						}
						Column(
							modifier = Modifier
								.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
								.clip(RoundedCornerShape(14.dp))
								.weight(1f)
								.background(Color(0xFFF8FAFC))
								.padding(13.dp)
						) {
							Text("Час", color = Color(0xFF64748B), fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
							Text("${exercise.durationMinutes} хв", color = Color(0xFF0F172A), fontSize = 14.sp, fontWeight = FontWeight.Medium)
						}
					}

					Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier.fillMaxWidth()
					) {
						Column(
							modifier = Modifier
								.padding(end = 8.dp)
								.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
								.clip(RoundedCornerShape(14.dp))
								.weight(1f)
								.background(Color(0xFFF8FAFC))
								.padding(13.dp)
						) {
							Text("Інвентар", color = Color(0xFF64748B), fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
							Text(exercise.equipment.ifBlank { "Без інвентарю" }, color = Color(0xFF0F172A), fontSize = 14.sp, fontWeight = FontWeight.Medium)
						}
						Column(
							modifier = Modifier
								.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
								.clip(RoundedCornerShape(14.dp))
								.weight(1f)
								.background(Color(0xFFF8FAFC))
								.padding(13.dp)
						) {
							Text("Басейн", color = Color(0xFF64748B), fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
							Text("$poolLengthMeters м", color = Color(0xFF0F172A), fontSize = 14.sp, fontWeight = FontWeight.Medium)
						}
					}
				}

				Column(
					modifier = Modifier
						.padding(bottom = 16.dp)
						.fillMaxWidth()
				) {
					Text(
						text = "Техніка виконання",
						color = Color(0xFF0F172A),
						fontSize = 18.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.padding(bottom = 12.dp)
					)
					parsedSteps.forEachIndexed { index, stepText ->
						val stepNumber = (index + 1).toString().padStart(2, '0')
						Row(
							modifier = Modifier
								.padding(bottom = if (index < parsedSteps.lastIndex) 12.dp else 0.dp)
								.fillMaxWidth()
						) {
							Text(
								text = stepNumber,
								color = Color(0xFF0066CC),
								fontSize = 18.sp,
								fontWeight = FontWeight.Medium,
								modifier = Modifier.padding(end = 15.dp)
							)
							Text(
								text = stepText,
								color = Color(0xFF64748B),
								fontSize = 14.sp,
								lineHeight = 20.sp,
								modifier = Modifier.weight(1f)
							)
						}
					}
				}

				if (!commonMistakes.isNullOrBlank()) {
					Column(
						modifier = Modifier
							.padding(bottom = 16.dp)
							.border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(14.dp))
							.clip(RoundedCornerShape(14.dp))
							.fillMaxWidth()
							.background(Color(0xFFFFFBEB))
							.padding(14.dp)
					) {
						Text(
							text = "Типові помилки",
							color = Color(0xFFB45309),
							fontSize = 14.sp,
							fontWeight = FontWeight.Bold,
							modifier = Modifier.padding(bottom = 4.dp)
						)
						Text(
							text = commonMistakes,
							color = Color(0xFF475569),
							fontSize = 13.sp,
							lineHeight = 19.sp
						)
					}
				}

				Column(modifier = Modifier.fillMaxWidth()) {
					Text(
						text = "Опис вправи",
						color = Color(0xFF0F172A),
						fontSize = 14.sp,
						fontWeight = FontWeight.Bold,
						modifier = Modifier.padding(bottom = 4.dp)
					)
					Text(
						text = exercise.description,
						color = Color(0xFF64748B),
						fontSize = 12.sp,
						lineHeight = 18.sp
					)
				}
			}

			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier
					.clip(RoundedCornerShape(99.dp))
					.fillMaxWidth()
					.background(Color(0xFF0066CC))
					.clickable { onCompleteExercise(exercise) }
					.padding(vertical = 18.dp)
			) {
				Text(
					text = "Позначити виконаним",
					color = Color(0xFFFFFFFF),
					fontSize = 16.sp,
					fontWeight = FontWeight.SemiBold
				)
			}
		}
	}
}