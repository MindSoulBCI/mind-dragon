package cn.mindsoul.pico.wishdragon.ui.game.components
import cn.mindsoul.pico.wishdragon.i18n.tr
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import com.pico.spatial.ui.design.*
import cn.mindsoul.pico.wishdragon.data.wishes.*

@OptIn(ExperimentalLayoutApi::class)
@Composable fun WishPanel(repository:WishRepository,user:String,onWish:(String)->Unit,close:()->Unit){
 val rows by repository.rows.collectAsStateWithLifecycle()
 var draft by rememberSaveable{mutableStateOf("")}
 var publish by rememberSaveable{mutableStateOf(false)}
 var tab by rememberSaveable{mutableStateOf(0)}
 var selectedWish by rememberSaveable(user){mutableStateOf<String?>(null)}
 var notice by rememberSaveable{mutableStateOf("")}
 val visible=when(tab){1->rows.filter{it.shared}.sortedWith(compareByDescending<DragonWish>{it.likes.size}.thenByDescending{it.date});2->rows.filter{it.author==user};else->rows.filter{it.shared}}
 Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Row(verticalAlignment=Alignment.CenterVertically){Text(if(tab==1)tr("心愿点赞榜","Top Liked Wishes")else tr("向神龙许愿","Make a Wish to the Dragon"),style=PicoTheme.typography.headlineMedium,modifier=Modifier.weight(1f));Button(onClick=close){Text(tr("收起","Hide"))}}
 if(tab==0){
 TextField(value=draft,onValueChange={draft=it.take(100);notice=""},placeholder={Text(tr("输入你的心愿…","Enter your wish…"))},modifier=Modifier.fillMaxWidth().height(120.dp))
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
 Switch(checked=publish,onCheckedChange={publish=it})
 Text(tr("允许上心愿墙","Share to wish wall"),modifier=Modifier.weight(1f))
 Text("${draft.length}/100",style=PicoTheme.typography.bodySmall)
 Button(enabled=draft.isNotBlank(),onClick={val error=repository.add(user,draft,publish);if(error.isEmpty()){onWish(draft.trim());draft="";notice=if(publish)tr("已保存并加入本机心愿墙","Saved and added to this device's wish wall")else tr("私人心愿已保存，仅自己可见","Private wish saved; only you can see it")}else notice=error}){Text(tr("许愿并开始倒计时","Wish & start countdown"))}
 }
 }
 Text(tr("本机账号心愿墙 · 未联网，暂不能查看其他设备用户","Local wish wall · Offline; wishes from other devices aren't shown"),style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)
 if(tab!=1&&notice.isNotEmpty())Text(notice,style=PicoTheme.typography.bodySmall)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf(tr("心愿看板","Wish Board"),tr("点赞排行榜","Top Liked"),tr("我的心愿","My Wishes")).forEachIndexed{i,title->Button(onClick={tab=i},modifier=Modifier.weight(1f)){Text((if(tab==i)"✓ "else"")+title)}}}
 if(tab==1){
 Row(verticalAlignment=Alignment.CenterVertically){
 Text(tr("按点赞人数排序","Sorted by likes"),style=PicoTheme.typography.bodySmall,modifier=Modifier.weight(1f))
 Text(visible.map{it.author}.distinct().size.let{n->tr("榜单人数：${n}人","People ranked: $n")},style=PicoTheme.typography.bodyMedium)
 }
 WishTableHeader()
 }
 Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
 if(tab==2){
 Row(verticalAlignment=Alignment.CenterVertically){
 Text(tr("我的心愿列表","My wish list"),style=PicoTheme.typography.titleMedium,modifier=Modifier.weight(1f))
 Text(tr("共${visible.size}条心愿","${visible.size} wishes"),style=PicoTheme.typography.bodyMedium)
 }
 }
 if(visible.isEmpty())Text(if(tab==1)tr("当前还没有榜单","No rankings yet")else if(tab==2)tr("你还没有心愿，请到心愿看板输入并提交。","No wishes yet. Write one on the Wish Board.")else tr("暂无公开心愿。开启上墙后，这台设备上的其他账号可以看到并点赞。","No shared wishes yet. Shared wishes can be seen and liked by other accounts on this device."))
 if(tab==2){
 FlowRow(horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
 visible.forEach{wish->ToggleableChip(isToggleOn=selectedWish==wish.id,onClick={selectedWish=if(selectedWish==wish.id)null else wish.id},modifier=Modifier.widthIn(max=320.dp),label={Text(wish.text,maxLines=1,overflow=TextOverflow.Ellipsis)})}
 }
 visible.firstOrNull{it.id==selectedWish}?.let{wish->
 Text(wish.text,style=PicoTheme.typography.titleMedium)
 Text(wish.date+if(wish.shared)tr(" · 已上墙"," · On wall")else tr(" · 仅自己可见"," · Private"),style=PicoTheme.typography.bodySmall)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 Button(onClick={onWish(wish.text);notice=tr("已使用所选心愿重新开始召唤","Summoning again with the selected wish")}){Text(tr("重新许愿","Wish again"))}
 Button(onClick={repository.visibility(wish.id,user,!wish.shared)}){Text(if(wish.shared)tr("从墙上撤回","Remove from wall")else tr("加入心愿墙","Add to wall"))}
 Button(onClick={repository.remove(wish.id,user);selectedWish=null}){Text(tr("删除","Delete"))}
 }
 }
 }else visible.forEachIndexed{index,wish->
 if(tab==1){WishTableRow(index+1,wish,user){repository.like(wish.id,user)}}
 else Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
 Text((if(tab==1)tr("第${index+1}名 · ","#${index+1} · ")else"")+wish.text,style=PicoTheme.typography.titleMedium)
 Text((if(wish.author==user)tr("我的心愿","My Wishes")else tr("本机用户 ${wish.author.takeLast(4)}","Local user ${wish.author.takeLast(4)}"))+" · ${wish.date}"+(if(!wish.shared)tr(" · 仅自己可见"," · Private")else tr(" · 已上墙"," · On wall")),style=PicoTheme.typography.bodySmall,color=PicoTheme.colorScheme.labelSecondary)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
 if(wish.shared)Button(onClick={repository.like(wish.id,user)}){Text((if(user in wish.likes)tr("已点赞 ","Liked ")else tr("点赞 ","Like "))+wish.likes.size)}
 if(wish.author==user){Button(onClick={repository.visibility(wish.id,user,!wish.shared)}){Text(if(wish.shared)tr("从墙上撤回","Remove from wall")else tr("加入心愿墙","Add to wall"))};Button(onClick={repository.remove(wish.id,user)}){Text(tr("删除","Delete"))}}
 }
 }}
 }
 }
}

@Composable private fun WishTableHeader(){
 Row(Modifier.fillMaxWidth().padding(vertical=10.dp),horizontalArrangement=Arrangement.spacedBy(10.dp)){
 Text(tr("序号","#"),Modifier.weight(.5f),style=PicoTheme.typography.bodySmall)
 Text(tr("心愿名称","Wish"),Modifier.weight(2.4f),style=PicoTheme.typography.bodySmall)
 Text(tr("心愿人","By"),Modifier.weight(1.1f),style=PicoTheme.typography.bodySmall)
 Text(tr("点赞心愿人数","Likes"),Modifier.weight(1.4f),style=PicoTheme.typography.bodySmall)
 Text(tr("心愿时间","Date"),Modifier.weight(1.2f),style=PicoTheme.typography.bodySmall)
 }
}
@Composable private fun WishTableRow(rank:Int,wish:DragonWish,user:String,like:()->Unit){
 Row(Modifier.fillMaxWidth().padding(vertical=8.dp),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=Alignment.CenterVertically){
 Text(rank.toString(),Modifier.weight(.5f),style=PicoTheme.typography.bodyMedium)
 Text(wish.text,Modifier.weight(2.4f),style=PicoTheme.typography.bodyMedium)
 Text(if(wish.author==user)tr("我","Me")else tr("本机用户 ${wish.author.takeLast(4)}","Local user ${wish.author.takeLast(4)}"),Modifier.weight(1.1f),style=PicoTheme.typography.bodySmall)
 Button(onClick=like,modifier=Modifier.weight(1.4f)){Text(tr("${wish.likes.size}人 · ","${wish.likes.size} · ")+if(user in wish.likes)tr("已赞","Liked")else tr("点赞","Like"))}
 Text(wish.date,Modifier.weight(1.2f),style=PicoTheme.typography.bodySmall)
 }
}
