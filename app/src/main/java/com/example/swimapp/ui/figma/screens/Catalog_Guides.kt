package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.example.swimapp.domain.SwimGuide
import com.example.swimapp.domain.SwimStyle

@Composable
fun Catalog_Guides(
	guides: List<SwimGuide>,
	searchQuery: String,
	selectedStyle: SwimStyle?,
	onSearchChange: (String) -> Unit,
	onStyleChange: (SwimStyle?) -> Unit,
	onSwitchToExercises: () -> Unit,
	onOpenGuide: (Int) -> Unit,
	onNavigateTab: (Int) -> Unit
) {
	val styleChips: List<Pair<String, SwimStyle?>> = listOf(
		"Усі" to null,
		"Дихання" to SwimStyle.BREATHING,
		"Кроль" to SwimStyle.FREESTYLE,
		"Брас" to SwimStyle.BREASTSTROKE,
		"На спині" to SwimStyle.BACKSTROKE
	)

	val guideIcons = listOf(
		Icons.Rounded.Info,
		Icons.Rounded.Star,
		Icons.Rounded.Favorite
	)

	val displayedGuides = remember(guides, selectedStyle) {
		if (selectedStyle == null) {
			guides
		} else {
			guides.filter {
				it.category.contains(selectedStyle.title, ignoreCase = true) ||
						it.title.contains(selectedStyle.title, ignoreCase = true)
			}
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
					.padding(bottom = 22.dp, start = 24.dp, end = 24.dp)
					.fillMaxWidth()
			) {
				Text(
					text = "Каталог гайдів та вправ",
					color = Color(0xFF0F172A),
					fontSize = 24.sp,
					fontWeight = FontWeight.Bold,
					modifier = Modifier.padding(bottom = 10.dp)
				)

				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.padding(bottom = 10.dp)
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
							.background(Color(0xFFFFFFFF))
							.clickable { onSwitchToExercises() }
							.padding(vertical = 10.dp)
					) {
						Text(
							text = "Вправи",
							color = Color(0xFF64748B),
							fontSize = 14.sp
						)
					}
					Column(
						horizontalAlignment = Alignment.CenterHorizontally,
						modifier = Modifier
							.clip(RoundedCornerShape(99.dp))
							.weight(1f)
							.background(Color(0xFF0066CC))
							.padding(vertical = 10.dp)
					) {
						Text(
							text = "Навчальні гайди",
							color = Color(0xFFFFFFFF),
							fontSize = 14.sp,
							fontWeight = FontWeight.Medium
						)
					}
				}

				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.padding(bottom = 10.dp)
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
						.padding(bottom = 10.dp)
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
					if (displayedGuides.isEmpty()) {
						Text(
							text = "Гайдів за вашим запитом не знайдено",
							color = Color(0xFF64748B),
							fontSize = 14.sp,
							modifier = Modifier.padding(vertical = 24.dp)
						)
					} else {
						displayedGuides.forEachIndexed { index, guide ->
							val iconVector = guideIcons[index % guideIcons.size]

							Column(
								modifier = Modifier
									.padding(bottom = 10.dp)
									.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
									.clip(RoundedCornerShape(14.dp))
									.fillMaxWidth()
									.background(Color(0xFFFFFFFF))
									.clickable { onOpenGuide(guide.id) }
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
											.clip(RoundedCornerShape(12.dp))
											.size(48.dp)
											.background(Color(0xFFEFF6FF))
									) {
										Icon(
											imageVector = iconVector,
											contentDescription = null,
											tint = Color(0xFF0066CC),
											modifier = Modifier.size(24.dp)
										)
									}
									Column(
										horizontalAlignment = Alignment.End,
										modifier = Modifier.weight(1f)
									) {
										Column(
											modifier = Modifier
												.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(99.dp))
												.clip(RoundedCornerShape(99.dp))
												.background(Color(0xFFFFFFFF))
												.padding(vertical = 7.dp, horizontal = 11.dp)
										) {
											Text(
												text = "${guide.readTimeMinutes} хв",
												color = Color(0xFF64748B),
												fontSize = 12.sp
											)
										}
									}
								}
								Text(
									text = guide.title,
									color = Color(0xFF0F172A),
									fontSize = 18.sp,
									lineHeight = 23.sp,
									fontWeight = FontWeight.Bold,
									modifier = Modifier.padding(bottom = 12.dp, start = 17.dp)
								)
								Text(
									text = guide.levelTitle,
									color = Color(0xFF0066CC),
									fontSize = 12.sp,
									modifier = Modifier.padding(start = 17.dp)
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