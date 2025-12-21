package com.r524.revengemyapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r524.revengemyapp.ui.theme.RevengeMyAppTheme
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.YearMonth
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import androidx.compose.foundation.border
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RevengeMyAppTheme {
                MenuScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen() {
    // 状態、変数定義
    val showTimer = remember { mutableStateOf(false) }
    val showCalendar = remember { mutableStateOf(false) }
    val showCountdown = remember { mutableStateOf(false) }
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    val currentTime = remember { 
        mutableStateOf(LocalTime.now().format(timeFormatter)) 
    }

    // 副作用
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentTime.value = LocalTime.now().format(timeFormatter)
        }
    }

    // UI構築
    if (showTimer.value) {
        // タイマー画面を表示
        TimerScreen(onBack = { showTimer.value = false })
    } else if (showCalendar.value) {
        // カレンダー画面を表示
        CalendarScreen(onBack = { showCalendar.value = false })
    } else if (showCountdown.value) {
        // カウントダウン画面を表示
        CountdownScreen(onBack = { showCountdown.value = false })
    } else {
        // メニュー画面を表示
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    title = { Text("524 app") }
                )
            }
        ) { paddingValues ->
            Column(modifier = Modifier.padding(paddingValues)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentTime.value,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 24.dp, horizontal = 16.dp)
                    )
                    Button(onClick = { showTimer.value = true }) {
                        Text("タイマー")
                    }
                    Button(onClick = { showCalendar.value = true }) {
                        Text("カレンダー")
                    }
                    Button(onClick = { showCountdown.value = true }) {
                        Text("カウントダウン")
                    }
                }
            }
        }
    }
}

// 秒数をMM:SS形式の文字列に変換する関数
fun formatTimeMMSS(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return String.format("%02d:%02d", minutes, remainingSeconds)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    onBack: () -> Unit
) {
    // タイマーの状態管理
    val remainingSeconds = remember { mutableStateOf(0) } // 残り秒数
    val isRunning = remember { mutableStateOf(false) } // タイマーが動作中か

    // カウントダウンの処理
    LaunchedEffect(isRunning.value) {
        if (isRunning.value && remainingSeconds.value > 0) {
            while (remainingSeconds.value > 0 && isRunning.value) {
                delay(1000)
                remainingSeconds.value--
            }
            // 0になったら停止
            if (remainingSeconds.value == 0) {
                isRunning.value = false
            }
        }
    }
    // UI構築
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("タイマー") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "戻る")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // タイマー表示（MM:SS形式）
            Text(
                text = formatTimeMMSS(remainingSeconds.value),
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 48.dp)
            )
            
            // 時間設定ボタン（分単位）
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                listOf(1, 5, 10, 30).forEach { minutes ->
                    Button(
                        onClick = {
                            remainingSeconds.value = minutes * 60
                            isRunning.value = false
                        },
                        enabled = !isRunning.value
                    ) {
                        Text("${minutes}分")
                    }
                }
            }
            
            // コントロールボタン
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                // スタート/ストップボタン
                Button(
                    onClick = {
                        if (remainingSeconds.value > 0) {
                            isRunning.value = !isRunning.value
                        }
                    },
                    enabled = remainingSeconds.value > 0
                ) {
                    Text(if (isRunning.value) "ストップ" else "スタート")
                }
                
                // リセットボタン
                Button(
                    onClick = {
                        remainingSeconds.value = 0
                        isRunning.value = false
                    },
                    enabled = !isRunning.value && remainingSeconds.value > 0
                ) {
                    Text("リセット")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onBack: () -> Unit
) {
    // 現在の年月を取得
    val currentDate = remember { LocalDate.now() }
    val yearMonth = YearMonth.from(currentDate)
    
    // その月の最初の日と最後の日を取得
    val firstDayOfMonth = yearMonth.atDay(1)
    val lastDayOfMonth = yearMonth.atEndOfMonth()
    
    // カレンダーの最初の日（月の最初の日が属する週の月曜日）
    val firstDayOfCalendar = firstDayOfMonth.with(DayOfWeek.MONDAY)
    
    // カレンダーの最後の日（月の最後の日が属する週の日曜日）
    val lastDayOfCalendar = lastDayOfMonth.with(DayOfWeek.SUNDAY)
    
    // 表示する日付のリストを作成
    val calendarDays = remember {
        generateSequence(firstDayOfCalendar) { it.plusDays(1) }
            .takeWhile { it <= lastDayOfCalendar }
            .toList()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("カレンダー") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "戻る")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // 年月の表示
            Text(
                text = "${yearMonth.year}年${yearMonth.monthValue}月",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // 曜日ヘッダー
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("月", "火", "水", "木", "金", "土", "日").forEach { dayOfWeek ->
                    Text(
                        text = dayOfWeek,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                    )
                }
            }
            
            // カレンダーのグリッド表示
            calendarDays.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    week.forEach { date ->
                        val isCurrentMonth = date.month == yearMonth.month
                        Text(
                            text = if (isCurrentMonth) date.dayOfMonth.toString() else "",
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                            color = if (isCurrentMonth) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                Color.Gray
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(8.dp)
                                .border(
                                    width = 1.dp,
                                    color = Color.LightGray
                                )
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountdownScreen(
    onBack: () -> Unit
) {
    // DatePickerの表示状態
    val showDatePicker = remember { mutableStateOf(false) }
    
    // DatePickerの状態管理
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    
    // 選択した日付を保存する状態
    val selectedDateMillis = remember { mutableStateOf<Long?>(null) }
    
    // 日付をフォーマットする関数
    fun formatDate(millis: Long?): String {
        if (millis == null) return "日付をえらぼう🐟"
        val date = Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")
        return date.format(formatter)
    }
    
    // 残り日数を計算する関数（1日単位、時間と分は切り捨て）
    fun calculateRemainingDays(selectedMillis: Long?): Long {
        if (selectedMillis == null) return 0
        
        // 選択した日付を取得（LocalDateは日付のみなので、時間は自動的に0時0分0秒として扱われる）
        val selectedDate = Instant.ofEpochMilli(selectedMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        
        // 現在の日付を取得
        val currentDate = LocalDate.now()
        
        // 残り日数を計算（選択日 - 現在日）
        val remainingDays = java.time.temporal.ChronoUnit.DAYS.between(currentDate, selectedDate)
        
        // 過去の日付が選択された場合は0を返す
        return if (remainingDays < 0) 0 else remainingDays
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("カウントダウン") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "戻る")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 選択した日付と残り日数の表示
            val remainingDays = calculateRemainingDays(selectedDateMillis.value)
            if (selectedDateMillis.value != null) {
                // 日付の表示（「まで」を追加）
                Text(
                    text = "${formatDate(selectedDateMillis.value)} まで",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                // 残り日数の表示
                Text(
                    text = if (remainingDays > 0) {
                        "あと ${remainingDays} 日"
                    } else {
                        "選択した日付は過去です"
                    },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (remainingDays > 0) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }
            
            // 日付選択ボタン
            Button(onClick = { showDatePicker.value = true }) {
                Text("日付を選択")
            }
            
            // DatePickerDialog
            if (showDatePicker.value) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker.value = false },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                // OKボタンで日付を確定
                                selectedDateMillis.value = datePickerState.selectedDateMillis
                                showDatePicker.value = false
                            },
                            enabled = datePickerState.selectedDateMillis != null
                        ) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker.value = false }) {
                            Text("キャンセル")
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MenuScreenPreview() {
    RevengeMyAppTheme {
        MenuScreen()
    }
}