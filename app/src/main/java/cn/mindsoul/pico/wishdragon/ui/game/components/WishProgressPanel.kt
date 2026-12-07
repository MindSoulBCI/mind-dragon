package cn.mindsoul.pico.wishdragon.ui.game.components
import cn.mindsoul.pico.wishdragon.i18n.tr
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.*
import cn.mindsoul.pico.wishdragon.domain.model.*
import kotlin.math.ceil
@Composable fun WishProgressPanel(s:GameState,event:(GameEvent)->Unit,close:()->Unit){
 Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(verticalAlignment=Alignment.CenterVertically){Text(tr("许愿过程","Wish Progress"),style=PicoTheme.typography.headlineMedium,modifier=Modifier.weight(1f));Button(onClick=close){Text(tr("收起","Hide"))}}
 Text(when{ s.summoned->tr("召唤成功 · 神龙已降临","Summoned · The Divine Dragon has arrived");s.charging&&s.bciMode&&s.focus<70->tr("等待模拟专注力达到70%","Waiting for simulated focus to reach 70%");s.charging&&s.charge>=9.1f->tr("龙珠汇聚 · 光芒绽放","Pearls converge · Light blooms");s.charging->tr("龙珠正在汇聚 · 剩余${ceil((10-s.charge).toDouble()).toInt()}秒","Pearls converging · ${ceil((10-s.charge).toDouble()).toInt()}s left");else->tr("许愿已暂停，可重新开始","Wish paused. You can start again.")},style=PicoTheme.typography.titleMedium)
 LinearProgressIndicator(progress={(s.charge/10f).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth())
 Text("${(s.charge*10).toInt()}% · "+if(s.summoned)tr("心愿已寄托给神龙","Your wish is entrusted to the Divine Dragon")else tr("许愿 → 龙珠汇聚 → 光芒绽放 → 神龙降临","Wish → Pearls converge → Light blooms → Dragon appears"),style=PicoTheme.typography.bodyMedium)
 Text(tr("心愿：${s.wish.take(48)}","Wish: ${s.wish.take(48)}"),style=PicoTheme.typography.bodySmall)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 if(s.charging)Button(onClick={event(GameEvent.CancelCharge)}){Text(tr("取消本次许愿","Cancel this wish"))}
 else Button(onClick={event(GameEvent.Start)},enabled=s.wish.isNotBlank()){Text(tr("再次许愿","Wish again"))}
 }
 }
}
