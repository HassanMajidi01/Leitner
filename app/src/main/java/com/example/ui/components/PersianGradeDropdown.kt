package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryIndigo

val ALL_GRADES = listOf(
    "پایه اول",
    "پایه دوم",
    "پایه سوم",
    "پایه چهارم",
    "پایه پنجم",
    "پایه ششم",
    "پایه هفتم",
    "پایه هشتم",
    "پایه نهم",
    "پایه دهم",
    "پایه یازدهم",
    "پایه دوازدهم"
)

@Composable
fun PersianGradeDropdown(
    selectedGrade: String,
    onGradeSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "پایه تحصیلی:"
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFE8EAF6), RoundedCornerShape(12.dp))
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("grade_dropdown"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.School,
                contentDescription = null,
                tint = PrimaryIndigo,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "$label $selectedGrade",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PrimaryIndigo,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = PrimaryIndigo
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            ALL_GRADES.forEach { grade ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = grade,
                            fontWeight = if (grade == selectedGrade) FontWeight.Bold else FontWeight.Normal,
                            color = if (grade == selectedGrade) PrimaryIndigo else Color.Black
                        )
                    },
                    onClick = {
                        onGradeSelected(grade)
                        expanded = false
                    }
                )
            }
        }
    }
}
