package cn.mindsoul.pico.wishdragon.ui.game.components
import cn.mindsoul.pico.wishdragon.i18n.AppLang
import cn.mindsoul.pico.wishdragon.i18n.setAppLang
import cn.mindsoul.pico.wishdragon.i18n.tr
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.*
import com.pico.spatial.ui.design.windows.AlertDialog
import cn.mindsoul.pico.wishdragon.R
import cn.mindsoul.pico.wishdragon.domain.model.*
import kotlin.math.ceil
private val DragonAction=Color(0xFF6750A4) // design-style: fixed-figma-color 统一规范沉浸和脑机入口
@Composable fun LanguageSwitch(){
 val context=LocalContext.current
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
 listOf("system" to tr("跟随系统","System"),"zh" to "中文","en" to "English").forEach{(mode,label)->
 ToggleableChip(isToggleOn=AppLang.mode==mode,onClick={setAppLang(context,mode)},label={Text(label,style=PicoTheme.typography.bodySmall)})
 }
 }
}
@Composable fun GameContent(s:GameState,event:(GameEvent)->Unit,enter:()->Unit,brain:()->Unit,session:DragonSceneSession,wishes:()->Unit){
 Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)){
 Image(painterResource(R.mipmap.ic_spatial_launcher),tr("意念神龙","Mind Dragon"),Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)))
 Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
 Text(tr("意念神龙","Mind Dragon"),style=PicoTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
 Text(tr("让专注点亮你的愿望","Let your focus light up your wish"),style=PicoTheme.typography.bodyMedium,color=PicoTheme.colorScheme.labelSecondary)
 LanguageSwitch()
 }
 Button(onClick=enter,colors=ButtonDefaults.buttonColors(DragonAction,Color.White)){Text(tr("沉浸召唤","Immersive Summon"))}
 Button(onClick=brain,colors=ButtonDefaults.buttonColors(DragonAction,Color.White)){Text(if(s.bciMode)tr("恢复到空间计算许愿","Back to spatial wishing")else tr("脑机接口模拟体验","BCI simulation"))}
 }
 Text(if(s.summoned)tr("蓝色 MindSoul 神龙","Blue MindSoul Divine Dragon")else tr("七颗龙珠 · 等待你的心愿","Seven Dragon Pearls · Awaiting your wish"),fontSize=30.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.align(Alignment.CenterHorizontally))
 Column(Modifier.align(Alignment.CenterHorizontally).width(360.dp),verticalArrangement=Arrangement.spacedBy(6.dp),horizontalAlignment=Alignment.CenterHorizontally){
 Text(if(s.summoned)tr("召唤成功","Summoned")else if(s.charging)tr("许愿倒计时 ${ceil((10f-s.charge).coerceAtLeast(0f).toDouble()).toInt()} 秒 · ${(s.charge*10).toInt()}%","Wish countdown ${ceil((10f-s.charge).coerceAtLeast(0f).toDouble()).toInt()}s · ${(s.charge*10).toInt()}%")else tr("许愿倒计时 · 10秒","Wish countdown · 10s"),style=PicoTheme.typography.titleMedium)
 LinearProgressIndicator(progress={(s.charge/10f).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth())
 }
 GameScene(s,event,false,Modifier.fillMaxWidth().weight(1f),session=session)
 Text(status(s),style=PicoTheme.typography.titleMedium)

 if(s.message.isNotEmpty())Text(s.message,style=PicoTheme.typography.bodySmall)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
 Text(tr("蓝色神龙","Blue Divine Dragon"),style=PicoTheme.typography.titleMedium)
 Button(onClick=wishes){Text(tr("心愿看板 / 写下心愿","Wish Board / Write a wish"))}
 Button(onClick={if(s.wish.isBlank())wishes()else event(GameEvent.Start)},enabled=!s.charging){Text(if(s.summoned)tr("再次许愿","Wish again")else tr("开始许愿","Make a wish"))}
 if(s.charging)Button(onClick={event(GameEvent.CancelCharge)}){Text(tr("取消许愿","Cancel wish"))}
 }
 if(s.bciMode){FocusControl(s,event)}


 Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
 Button(onClick={event(GameEvent.Reset)}){Text(tr("召回到面前","Bring to front"))}
 if(s.hidden||s.hiddenParts.isNotEmpty())Button(onClick={event(GameEvent.Show)}){Text(tr("恢复显示","Show again"))}
 if(s.selected){Button(onClick={event(GameEvent.Hide)}){Text(tr("隐藏选中","Hide selected"))};Button(onClick={event(GameEvent.Delete)}){Text(tr("移出场景","Remove"))}}
 Text(if(s.wish.isBlank())tr("先写下心愿，开始倒计时召唤神龙","Write a wish to start the countdown and summon the dragon")else tr("心愿：${s.wish.take(32)}","Wish: ${s.wish.take(32)}")+(if(s.wish.length>32)"…"else""),modifier=Modifier.weight(1f),style=PicoTheme.typography.bodyMedium)
 }
 MindSoulSupport()
 }
}

fun status(s:GameState):String=when {
 s.creatures.isEmpty()->tr("场景已清空 · 重新许愿恢复龙珠","Scene cleared · Make a wish to restore the pearls")
 s.hidden->tr("已隐藏 · 点击恢复显示","Hidden · Tap Show again")
 s.summoned->tr("召唤成功 · 神龙已来到你的空间","Summoned · The Divine Dragon is in your space")
 s.charging&&s.bciMode&&s.focus<70->tr("等待专注 · 调整模拟专注力至70%以上","Waiting for focus · Raise simulated focus above 70%")
 s.charging&&s.charge>=9.1f->tr("龙珠汇聚 · MindSoul光芒绽放","Pearls converge · MindSoul light blooms")
 s.charging->tr("许愿 ${(s.charge*10).toInt()}% · 再保持${ceil((10f-s.charge).toDouble()).toInt()}秒","Wish ${(s.charge*10).toInt()}% · Hold ${ceil((10f-s.charge).toDouble()).toInt()}s more")
 else->if(s.bciMode)tr("模拟专注力≥70%并持续10秒，召唤神龙","Hold simulated focus ≥70% for 10s to summon the dragon")else tr("点击许愿开始10秒倒计时，召唤蓝色神龙","Tap Make a wish for a 10s countdown to summon the blue dragon")
}
@Composable private fun FocusControl(s:GameState,event:(GameEvent)->Unit){
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Text(tr("模拟专注力 ${s.focus}%","Simulated focus ${s.focus}%"),style=PicoTheme.typography.bodyMedium)
 Slider(value=s.focus.toFloat(),onValueChange={event(GameEvent.Focus(it.toInt()))},valueRange=0f..100f,modifier=Modifier.weight(1f))
 Text(tr("非真实脑电采集","Simulated, not real EEG"),style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)
 }
}
@Composable fun CompactControls(s:GameState,e:(GameEvent)->Unit,exit:()->Unit,brain:()->Unit){
 Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Text(tr("意念神龙 · 沉浸召唤","Mind Dragon · Immersive Summon"),style=PicoTheme.typography.titleMedium)
 Text(status(s),style=PicoTheme.typography.bodySmall)
 Button(onClick=exit,modifier=Modifier.fillMaxWidth()){Text(tr("退出沉浸 · 返回主看板","Exit immersive · Back to main board"))}
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 Button(onClick={e(if(s.hidden)GameEvent.Show else GameEvent.Reset)},modifier=Modifier.weight(1f)){Text(if(s.hidden)tr("恢复显示","Show again")else tr("召回到面前","Bring to front"))}
 Button(onClick={e(if(s.charging)GameEvent.CancelCharge else GameEvent.Start)},modifier=Modifier.weight(1f)){Text(if(s.charging)tr("取消蓄能","Cancel charge")else tr("再次许愿","Wish again"))}
 }
 Button(onClick=brain,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(DragonAction,Color.White)){Text(if(s.bciMode)tr("恢复到空间计算许愿","Back to spatial wishing")else tr("脑机接口模拟体验","BCI simulation"))}
 Text(tr("逐颗拖动 · 双手旋转缩放 · 悬停圆点发光","Drag each pearl · Rotate/scale with two hands · Hover to glow"),style=PicoTheme.typography.bodySmall)
 }
}
