package com.example.swimapp.ui.figma

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.example.swimapp.R

@Composable
fun Greeting_Screen(
	onStartClick: () -> Unit = {}
) {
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
				.padding(top = 24.dp, start = 24.dp, end = 24.dp)
				.verticalScroll(rememberScrollState())
		) {
			Image(
				painter = painterResource(id = R.drawable.greeting_mockup),
				contentDescription = "Персональний план відновлення",
				contentScale = ContentScale.Crop,
				modifier = Modifier
					.padding(bottom = 40.dp)
					.clip(shape = RoundedCornerShape(28.dp))
					.height(430.dp)
					.fillMaxWidth()
			)
			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier
					.padding(bottom = 32.dp)
					.fillMaxWidth()
			) {
				Text(
					text = "Персональний план відновлення у плаванні",
					color = Color(0xFF0F172A),
					fontSize = 26.sp,
					lineHeight = 32.sp,
					fontWeight = FontWeight.Bold,
					textAlign = TextAlign.Center,
					modifier = Modifier.padding(bottom = 12.dp)
				)
				Text(
					text = "Адаптивні програми тренувань, вправи на техніку та трекер прогресу саме під ваш рівень.",
					color = Color(0xFF475569),
					fontSize = 14.sp,
					lineHeight = 20.sp,
					textAlign = TextAlign.Center,
					modifier = Modifier.padding(bottom = 20.dp)
				)
				Column(
					horizontalAlignment = Alignment.CenterHorizontally,
					modifier = Modifier
						.padding(bottom = 12.dp)
						.clip(shape = RoundedCornerShape(100.dp))
						.fillMaxWidth()
						.background(
							color = Color(0xFF0066CC),
							shape = RoundedCornerShape(100.dp)
						)
						.clickable { onStartClick() }
						.padding(vertical = 15.dp)
				) {
					Text(
						text = "Розпочати",
						color = Color(0xFFFFFFFF),
						fontSize = 16.sp,
						fontWeight = FontWeight.SemiBold
					)
				}
				Text(
					text = "Опитування займе менше 1 хвилини",
					color = Color(0xFF94A3B8),
					fontSize = 11.sp
				)
			}
		}
	}
}