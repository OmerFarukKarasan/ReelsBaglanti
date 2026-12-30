package com.example.reelsbaglanti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import java.util.Locale

private val ink=Color(0xFF142B32)
private val green=Color(0xFF006956)
private val paper=Color(0xFFF5F6F1)
private val mint=Color(0xFFBCF4CF)
private val tr=Locale.forLanguageTag("tr-TR")
private fun Int.tl()=String.format(tr,"%,d TL",this)
class MainActivity:ComponentActivity(){
    private val store by lazy { Store(applicationContext) }
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme=lightColorScheme(primary=green,background=paper,onSurface=ink,surface=Color.White)){
                Board(store)
            }
        }
    }
    override fun onDestroy(){store.close();super.onDestroy()}
}
@Composable private fun Field(label:String,value:String,number:Boolean=false,lines:Int=1,edit:(String)->Unit){
    OutlinedTextField(value,{if(it.length<= (if(number) 7 else if(lines>1) 600 else 72) && (!number||it.all(Char::isDigit)))edit(it)},
        Modifier.fillMaxWidth(),label={Text(label)},singleLine=lines==1,minLines=lines,
        keyboardOptions=KeyboardOptions(keyboardType=if(number)KeyboardType.Number else KeyboardType.Text),
        shape=RoundedCornerShape(14.dp))
}
@Composable private fun Action(title:String,enabled:Boolean=true,click:()->Unit){
    Button(onClick=click,enabled=enabled,modifier=Modifier.fillMaxWidth().heightIn(min=50.dp)){Text(title,fontWeight=FontWeight.Bold)}
}
@Composable private fun Heading(s:String){ Text(s,fontSize=26.sp,lineHeight=31.sp,fontWeight=FontWeight.Bold) }
@Composable private fun Board(db:Store){
    var brand by rememberSaveable { mutableStateOf(false) }
    var only by rememberSaveable { mutableStateOf(false) }
    var page by rememberSaveable { mutableIntStateOf(0) }
    var search by rememberSaveable { mutableStateOf("") }
    var version by remember { mutableIntStateOf(0) }
    val jobs=remember(version){db.jobs()}
    val bids=remember(version){db.bids()}
    val job=jobs.find{it.id==page}
    fun refresh(){version++;page=0;only=false;search=""}
    BackHandler(page!=0){page=0}
    Surface(Modifier.fillMaxSize(),color=paper){
        Column(Modifier.safeDrawingPadding().imePadding().padding(horizontal=20.dp)){
            Row(Modifier.fillMaxWidth().heightIn(min=58.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
                Text("ReelsBağlantı",fontSize=21.sp,fontWeight=FontWeight.Black,color=green)
                if(page!=0) TextButton({page=0}){Text("←  Geri")}
                else Text("YEREL DEMO",fontSize=11.sp,letterSpacing=1.sp,color=green)
            }
            key(page,brand,only){
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom=32.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
                    if(page==0){
                        Row(Modifier.fillMaxWidth().background(Color.White,RoundedCornerShape(30.dp)).padding(4.dp)){
                            listOf("Üretici","Marka").forEachIndexed { i,s ->
                                val active=brand==(i==1)
                                Button({brand=i==1;only=false;search=""},Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=if(active)ink else Color.White,contentColor=if(active)Color.White else ink)){Text(s)}
                            }
                        }
                        Heading(if(brand)"İlan yönetimi" else "İş birlikleri")
                        if(brand) Action("+  Yeni ilan"){page=-1}
                        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                            FilterChip(!only,{only=false},{Text("Tüm ilanlar")})
                            FilterChip(only,{only=true},{Text((if(brand)"Gelen teklifler" else "Tekliflerim")+" · "+bids.size)})
                        }
                        Field("İlan, marka veya kategori ara",search){search=it}
                        val visible = filterJobs(jobs, bids, only, search)
                        if(visible.isEmpty())Text(if(only&&bids.isEmpty())"Henüz teklif yok." else "Eşleşen ilan yok.")
                        visible.forEach { j ->
                            Surface(onClick={page=j.id},shape=RoundedCornerShape(20.dp),color=Color.White){
                                Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                                    Text(j.brand+"   /   "+j.category,color=green,fontWeight=FontWeight.SemiBold)
                                    Text(j.title,fontSize=21.sp,lineHeight=26.sp,fontWeight=FontWeight.Bold)
                                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                                        Text(j.budget.tl(),fontWeight=FontWeight.Bold)
                                        Text(bids[j.id]?.status?:"İncele  →",color=green)
                                    }
                                }
                            }
                        }
                    } else if(page==-1){
                        NewJobForm(db, ::refresh)
                    } else if(job!=null){
                        val bid=bids[page]
                        Column(Modifier.fillMaxWidth().background(ink,RoundedCornerShape(22.dp)).padding(22.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                            Text(job.brand+"  /  "+job.category,color=mint)
                            Text(job.title,fontSize=25.sp,lineHeight=31.sp,fontWeight=FontWeight.Bold,color=Color.White)
                            Text("Bütçe   "+job.budget.tl(),color=mint,fontWeight=FontWeight.Bold)
                        }
                        Text("Çekim detayları",fontWeight=FontWeight.Bold)
                        Text(job.info,lineHeight=23.sp)
                        HorizontalDivider()
                        if(bid!=null){
                            Text(bid.status,Modifier.background(mint,RoundedCornerShape(12.dp)).padding(10.dp),color=ink)
                            Heading("Teklif · "+bid.price.tl())
                            Text(bid.note)
                            if(brand&&bid.status=="Bekliyor"){
                                Action("Teklifi kabul et"){db.decide(page,"Kabul edildi");version++}
                                OutlinedButton({db.decide(page,"Reddedildi");version++},Modifier.fillMaxWidth()){Text("Reddet")}
                            }
                        } else if(!brand){
                            var price by rememberSaveable{mutableStateOf("")}
                            var note by rememberSaveable{mutableStateOf("")}
                            Heading("Teklif ver")
                            Field("Teklif tutarı (TL)",price,true){price=it}
                            Field("Çekim fikrin",note,lines=2){note=it}
                            Action("Teklifi gönder",(price.toIntOrNull()?:0)>0&&note.isNotBlank()){
                                db.offer(page,price.toInt(),note.trim());version++
                            }
                        } else Text("Bu ilana henüz teklif gelmedi.")
                        if(brand){
                            var confirm by remember{mutableStateOf(false)}
                            TextButton({confirm=true}){Text("İlanı sil",color=Color(0xFFA43030))}
                            if(confirm) AlertDialog(onDismissRequest={confirm=false},title={Text("İlan silinsin mi?")},text={Text("İlan ve varsa bağlı teklif kalıcı olarak silinir.")},confirmButton={TextButton({db.remove(page);refresh()}){Text("Sil")}},dismissButton={TextButton({confirm=false}){Text("Vazgeç")}})
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewJobForm(db: Store, onPublished: () -> Unit) {
    var brand by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var budget by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf("") }

    Heading("Yeni ilan")
    Field("Marka adı", brand) { brand = it }
    Field("İlan başlığı", title) { title = it }
    Field("Kategori", category) { category = it }
    Field("Bütçe (TL)", budget, true) { budget = it }
    Field("Video süresi ve çekim detayları", details, lines = 3) { details = it }
    Text("Tüm alanları doldur ve pozitif bir tam sayı gir.", fontSize = 13.sp)

    val amount = budget.toIntOrNull() ?: 0
    val complete = listOf(brand, title, category, details).all { it.isNotBlank() }
    Action("İlanı yayımla", complete && amount > 0) {
        db.publish(brand.trim(), title.trim(), details.trim(), amount, category.trim())
        onPublished()
    }
}

internal fun filterJobs(jobs: List<Job>, bids: Map<Int, Bid>, onlyWithBids: Boolean, search: String): List<Job> {
    val query = search.trim().lowercase(tr)
    return jobs.filter { job ->
        val matches = "${job.brand} ${job.title} ${job.category}".lowercase(tr).contains(query)
        matches && (!onlyWithBids || job.id in bids)
    }
}
