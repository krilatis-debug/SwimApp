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
import com.skydoves.landscapist.*
import com.skydoves.landscapist.coil3.*

@Composable
fun Choice_3(
	selectedPoolLength: Int,
	selectedEquipment: List<String>,
	onSelectPoolLength: (Int) -> Unit,
	onToggleEquipment: (String) -> Unit,
	onClearEquipment: () -> Unit,
	onBackClick: () -> Unit,
	onNextClick: () -> Unit
) {
	val poolOptions = listOf(
		"25 м" to 25,
		"50 м" to 50,
		"Інше" to 20
	)

	val equipmentItems = listOf(
		"Дошка для плавання",
		"Колобашка",
		"Короткі ласти",
		"Лопатки для веслування",
		"Трубка"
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
			// Стрілка назад + прогрес-бар (крок 3 з 5)
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier
					.padding(bottom = 28.dp, start = 24.dp)
					.fillMaxWidth()
			) {
				CoilImage(
					imageModel = { "https://storage.googleapis.com/tagjs-prod.appspot.com/v1/hAZ1qD9Xkn/njvvr7lm_expires_30_days.png" },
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
								.background(
									color = if (stepIndex <= 2) Color(0xFF0066CC) else Color(0xFFDCE7F3)
								)
						)
					}
				}
			}

			Text(
				text = "Умови та екіпірування",
				color = Color(0xFF0F172A),
				fontSize = 24.sp,
				fontWeight = FontWeight.Bold,
				modifier = Modifier.padding(bottom = 28.dp, start = 24.dp)
			)

			// Довжина басейну
			Column(
				modifier = Modifier
					.padding(bottom = 28.dp, start = 24.dp)
					.fillMaxWidth()
			) {
				Text(
					text = "Довжина басейну",
					color = Color(0xFF0F172A),
					fontSize = 14.sp,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.padding(bottom = 14.dp)
				)
				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier.fillMaxWidth()
				) {
					poolOptions.forEachIndexed { index, (label, meters) ->
						val isSelected = if (meters == 20) {
							selectedPoolLength != 25 && selectedPoolLength != 50
						} else {
							selectedPoolLength == meters
						}

						Column(
							horizontalAlignment = Alignment.CenterHorizontally,
							modifier = Modifier
								.padding(end = if (index < poolOptions.lastIndex) 12.dp else 0.dp)
								.border(
									width = 1.dp,
									color = if (isSelected) Color(0xFF0066CC) else Color(0xFFE2E8F0),
									shape = RoundedCornerShape(14.dp)
								)
								.clip(shape = RoundedCornerShape(14.dp))
								.weight(1f)
								.background(
									color = if (isSelected) Color(0xFFEFF6FF) else Color(0xFFFFFFFF)
								)
								.clickable { onSelectPoolLength(meters) }
								.padding(vertical = 26.dp)
						) {
							Text(
								text = label,
								color = if (isSelected) Color(0xFF0066CC) else Color(0xFF0F172A),
								fontSize = 22.sp,
								fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
							)
						}
					}
				}
			}

			// Наявний інвентар
			Column(
				modifier = Modifier
					.padding(bottom = 32.dp, start = 24.dp)
					.fillMaxWidth()
			) {
				Text(
					text = "Наявний інвентар",
					color = Color(0xFF0F172A),
					fontSize = 14.sp,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.padding(bottom = 10.dp)
				)

				equipmentItems.forEach { item ->
					val isChecked = item in selectedEquipment
					Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier
							.fillMaxWidth()
							.clip(RoundedCornerShape(10.dp))
							.clickable { onToggleEquipment(item) }
							.padding(vertical = 10.dp, horizontal = 4.dp)
					) {
						Box(
							contentAlignment = Alignment.Center,
							modifier = Modifier
								.padding(end = 14.dp)
								.size(20.dp)
								.clip(RoundedCornerShape(4.dp))
								.background(
									if (isChecked) Color(0xFF0066CC) else Color.Transparent
								)
								.border(
									width = 2.dp,
									color = if (isChecked) Color(0xFF0066CC) else Color(0xFF49454F),
									shape = RoundedCornerShape(4.dp)
								)
						) {
							if (isChecked) {
								Text(
									text = "✓",
									color = Color.White,
									fontSize = 13.sp,
									fontWeight = FontWeight.Bold
								)
							}
						}
						Text(
							text = item,
							color = if (isChecked) Color(0xFF0F172A) else Color(0xFF64748B),
							fontSize = 14.sp,
							fontWeight = if (isChecked) FontWeight.Medium else FontWeight.Normal
						)
					}
				}

				// Пункт "Нічого немає / Лише окуляри та шапочка"
				val isNoneSelected = selectedEquipment.isEmpty()
				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.fillMaxWidth()
						.clip(RoundedCornerShape(10.dp))
						.clickable { onClearEquipment() }
						.padding(vertical = 10.dp, horizontal = 4.dp)
				) {
					Box(
						contentAlignment = Alignment.Center,
						modifier = Modifier
							.padding(end = 14.dp)
							.size(20.dp)
							.clip(CircleShape)
							.background(
								if (isNoneSelected) Color(0xFF0066CC) else Color.Transparent
							)
							.border(
								width = 2.dp,
								color = if (isNoneSelected) Color(0xFF0066CC) else Color(0xFF49454F),
								shape = CircleShape
							)
					) {
						if (isNoneSelected) {
							Box(
								modifier = Modifier
									.size(8.dp)
									.clip(CircleShape)
									.background(Color.White)
							)
						}
					}
					Text(
						text = "Нічого немає / Лише окуляри та шапочка",
						color = if (isNoneSelected) Color(0xFF0F172A) else Color(0xFF64748B),
						fontSize = 14.sp,
						fontWeight = if (isNoneSelected) FontWeight.Medium else FontWeight.Normal
					)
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