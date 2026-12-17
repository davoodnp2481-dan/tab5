package com.industrial.simulator.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.industrial.simulator.R

private class HelpSection(val title: String, val images: List<Int>, val text: String)

private val SECTIONS = listOf(
    HelpSection("آشنایی با برنامه", listOf(R.drawable.cab_open),
        "مدارآزما یک آزمایشگاه برق صنعتی است. می‌توانید تابلو برق یا میز کار را بچینید، سیم‌کشی کنید، مدار را روشن کنید و ببینید کنتاکتور، لامپ و موتور چه می‌کنند. همه‌چیز بدون اینترنت کار می‌کند."),
    HelpSection("صفحه‌ی اصلی", emptyList(),
        "«پروژه‌های کارگاهی» درس‌های قدم‌به‌قدم است. «کارگاه برق» تابلو برق یا میز کار آزاد را باز می‌کند. «طراحی و شبیه‌سازی» برای رسم نقشه‌ی مدار است. «پروژه‌های آموزشی» مدارهای آماده دارد و «باز کردن پروژه» کار ذخیره‌شده را برمی‌گرداند."),
    HelpSection("کارگاه برق: تابلو و میز کار", listOf(R.drawable.cab_open, R.drawable.cab_bench),
        "در تابلو قطعات روی ریل نصب می‌شوند و سیم‌ها از داکت می‌گذرند. روی میز کار قطعات آزادانه چیده می‌شوند و سیم‌ها از لابه‌لای قطعات و داکت عبور می‌کنند. با دو انگشت بزرگ‌نمایی و جابه‌جایی کنید. دکمه‌ی «نمای کامل» همه‌چیز را دوباره در صفحه می‌آورد."),
    HelpSection("افزودن و جابه‌جایی قطعات", listOf(R.drawable.cab_rail, R.drawable.cab_duct),
        "از نوار پایین «قطعات» را بزنید؛ فهرست قطعات در کنار صفحه باز می‌ماند تا چند قطعه پشت‌سرهم اضافه کنید. ابتدا ریل و داکت را بگذارید، بعد دستگاه‌ها را. قطعه را بکشید تا جابه‌جا شود؛ با لمس قطعه، گزینه‌های «چرخش»، «ویرایش» و «حذف» ظاهر می‌شود."),
    HelpSection("سیم‌کشی", listOf(R.drawable.cab_w_brown, R.drawable.cab_w_blue, R.drawable.cab_w_black),
        "یک ترمینال را لمس کنید و بعد ترمینال مقصد را. رنگ سیم‌ها خودکار است: فاز قهوه‌ای، مشکی و طوسی، نول آبی، ارت سبز-زرد، فرمان قرمز و سیم‌های کنتاکت کمکی نارنجی. سیم را لمس کنید تا رنگ یا حذف آن را تغییر دهید."),
    HelpSection("شبیه‌سازی", emptyList(),
        "دکمه‌ی «شروع شبیه‌سازی» مدار را برق‌دار می‌کند. شستی را نگه دارید، کلید و مینیاتوری را لمس کنید تا وصل و قطع شوند. «توقف» شبیه‌سازی را می‌بندد و «ریست کلیدها» همه‌ی کلیدها را به حالت اول برمی‌گرداند. بی‌متال را لمس کنید تا عمل کند و دکمه‌ی RESET آن را برگردانید."),
    HelpSection("کنتاکتور، کنتاکت کمکی و بی‌متال", listOf(R.drawable.cab_contactor, R.drawable.cab_aux, R.drawable.cab_thermal),
        "کنتاکتور با ولتاژ دو سر A1 و A2 وصل می‌شود. کنتاکت کمکی روی کنتاکتور سوار می‌شود و سیم‌هایش از شکاف مشکی بین ترمینال‌های قدرت می‌گذرد. بی‌متال زیر کنتاکتور نصب می‌شود و در اضافه‌بار مدار فرمان را قطع می‌کند."),
    HelpSection("مینیاتوری و محافظ جان", listOf(R.drawable.cab_mcb1on, R.drawable.cab_mcb3on, R.drawable.cab_rcdon),
        "با لمس اهرم، کلید وصل یا قطع می‌شود. محافظ جان فقط وقتی کار می‌کند که هم فاز و هم نول به آن برسد؛ دکمه‌ی TEST آن را قطع می‌کند. اگر فاز به ترمینال‌های پایین مینیاتوری برسد، فازمتر روی همان ترمینال هم نشان می‌دهد، حتی بدون سیم."),
    HelpSection("فازمتر", listOf(R.drawable.cab_tester),
        "فازمتر همیشه کنار آواتار استاد است. آن را لمس کنید و بکشید؛ فقط وقتی خودش را لمس می‌کنید حرکت می‌کند و بقیه‌ی کارهایتان مزاحمی ندارد. نوک آن را روی ترمینال بگذارید؛ فقط روی فاز روشن می‌شود، نه نول و ارت. اگر چند ثانیه استفاده نشود خودش برمی‌گردد و اگر آن را روی جایگاهش رها کنید همان‌جا می‌ماند."),
    HelpSection("روی درب تابلو", listOf(R.drawable.cab_lampf0, R.drawable.cab_voltf, R.drawable.cab_self),
        "چراغ سیگنال، ولت‌متر و سلکتور روی درب نصب می‌شوند. ولت‌متر ولتاژ لحظه‌ای را با رقم‌های هفت‌قسمتی نشان می‌دهد؛ هر یک ثانیه خودکار بین R-S، S-T، T-R و R-N، S-N، T-N عوض می‌شود و نشانگر زیر رقم‌ها اندازه‌گیری فعلی را نشان می‌دهد. درب را با دکمه‌ی درب باز و بسته کنید."),
    HelpSection("تایمر و رله کنترل فاز", listOf(R.drawable.cab_timer2, R.drawable.cab_relay),
        "در تایمر چراغ سبز یعنی بوبین برق دارد و خط نارنجی نشان می‌دهد کنتاکت 15 به 18 یا به 16 وصل است. رله کنترل فاز وقتی هر سه فاز سالم باشد وصل می‌شود؛ اگر فازی قطع شود چراغ قرمز آن روشن می‌شود."),
    HelpSection("میز کار: کلیدها، لامپ، فتوسل و خازن", listOf(R.drawable.cab_swa, R.drawable.cab_swb, R.drawable.cab_swc, R.drawable.cab_swd, R.drawable.cab_bulb, R.drawable.cab_photo, R.drawable.cab_cap),
        "کلید تک‌پل، دوپل، تبدیل و صلیبی با لمس تغییر وضعیت می‌دهند. فتوسل با لمس «شب» می‌شود: وقتی فاز و نول دارد و تاریک است، خروجی Load وصل می‌شود. خازن راه‌انداز برای راه‌اندازی موتور سه‌فاز با برق تکفاز است. در این برنامه اتصال ساده‌شده است: اگر فاز و نول به دو ترمینال موتور برسد و خازن بین آن دو و ترمینال سوم باشد، موتور می‌چرخد."),
    HelpSection("موتور سه‌فاز", listOf(R.drawable.motor_3ph),
        "موتور سه‌فاز و موتور تک‌فاز از «بار و ابزار» هم در تابلو و هم در میز کار اضافه می‌شوند. سه‌فاز: U، V و W را به خروجی کنتاکتور و بی‌متال وصل کنید. تک‌فاز: فاز و نول را به U1 و U2 بدهید."),
    HelpSection("استاد هوشمند", emptyList(),
        "استاد در بالای صفحه می‌بیند شما چه می‌کنید و بر پایه‌ی وضعیت واقعی مدار راهنمایی می‌دهد. می‌توانید «میدونی که...» را بزنید، متن را ببندید یا او را ساکت کنید. هر چیزی که می‌گوید از شبیه‌ساز می‌آید، نه حدس."),
    HelpSection("ذخیره و عکس", emptyList(),
        "«ذخیره» چند جای ذخیره برای هر بخش دارد. «عکس» تصویر میز کار یا تابلو را می‌گیرد و برای ارسال آماده می‌کند. «تابلو» تابلوی تازه کنار تابلوی فعلی می‌گذارد یا آخرین را برمی‌دارد."),
)

@Composable
fun HelpScreen(onBack: () -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onBack)
    Column(Modifier.fillMaxSize().background(Color(0xFFF2F5F8))) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF2E7D32)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("راهنمایی", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onBack) { Text("بازگشت", color = Color.White) }
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(SECTIONS) { sec ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(sec.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color(0xFF1B5E20))
                        if (sec.images.isNotEmpty()) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                            sec.images.forEach { Image(painterResource(it), null, Modifier.height(if (sec.images.size > 2) 70.dp else 120.dp).weight(1f, fill = false), contentScale = ContentScale.Fit) }
                        }
                        Text(sec.text, fontSize = 14.sp, lineHeight = 24.sp, textAlign = TextAlign.Start)
                    }
                }
            }
        }
    }
}
