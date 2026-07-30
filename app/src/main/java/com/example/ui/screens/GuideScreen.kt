package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.RedPrimary

@Composable
fun GuideScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
    ) {
        item {
            Text(
                text = "কীভাবে ভিডিও ডাউনলোড করবেন? (How To Use)",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "সহজ ৪ টি ধাপে যেকোনো ইউটিউব ভিডিও বা এমপি৩ ডাউনলোড করুন",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        val steps = listOf(
            Triple(
                "১",
                "ইউটিউব অ্যাপস থেকে লিংক কপি করুন",
                "YouTube অ্যাপসে গিয়ে কাঙ্ক্ষিত ভিডিওটি ওপেন করে Share > Copy Link অপশনে প্রেস করুন।"
            ),
            Triple(
                "২",
                "অ্যাপসে এসে লিংক পেস্ট করুন",
                "আমাদের অ্যাপসের 'ডাউনলোডার' ট্যাবে লিংক ইনপুট বক্সে 'পেস্ট করুন' বাটনে ক্লিক করুন।"
            ),
            Triple(
                "৩",
                "তথ্য বিশ্লেষণ বাটনে চাপ দিন",
                "'Analyze Link' বাটনে প্রেস করলে ভিডিওর নাম, থাম্বনেইল এবং সকল ভিডিও-অডিও কোয়ালিটি অপশন দেখা যাবে।"
            ),
            Triple(
                "৪",
                "কোয়ালিটি পছন্দ করে ডাউনলোড করুন",
                "১০৮০পি ফুল এইচডি, ৭২০পি এইচডি, অথবা এমপি৩ অডিও ফরম্যাটের পাশে 'ডাউনলোড' বাটনে চাপ দিন।"
            )
        )

        items(steps.size) { index ->
            val (stepNum, title, desc) = steps[index]
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = CircleShape,
                        color = RedPrimary,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stepNum,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = desc,
                            fontSize = 13.sp,
                            color = Color.LightGray,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FolderSpecial,
                            contentDescription = null,
                            tint = RedPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ডাউনলোড ফাইল কোথায় পাবেন?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "সকল ডাউনলোডকৃত ফাইল অ্যাপসের 'লাইব্রেরি' ট্যাবে এবং ডিভাইসের Internal Storage > Downloads ফোল্ডারে সংরক্ষিত থাকে। আপনি সরাসরি অ্যাপসের লাইব্রেরি থেকে যেকোনো সময় ভিডিও ও অডিও প্লে করতে পারবেন।",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}
