package com.example.reelsbaglanti

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Job(val id:Int,val brand:String,val title:String,val info:String,val budget:Int,val category:String)
data class Bid(val job:Int,val price:Int,val note:String,val status:String)

class Store(context:Context): SQLiteOpenHelper(context,"reels.db",null,1) {
    override fun onConfigure(db:SQLiteDatabase) { db.setForeignKeyConstraintsEnabled(true) }
    override fun onCreate(db:SQLiteDatabase) {
        db.execSQL("CREATE TABLE jobs(id INTEGER PRIMARY KEY AUTOINCREMENT, brand TEXT, title TEXT, info TEXT, budget INTEGER CHECK(budget>0), category TEXT)")
        db.execSQL("CREATE TABLE bids(job INTEGER PRIMARY KEY REFERENCES jobs(id) ON DELETE CASCADE, price INTEGER CHECK(price>0), note TEXT, status TEXT DEFAULT 'Bekliyor' CHECK(status IN ('Bekliyor','Kabul edildi','Reddedildi')))")
        insertJob(db, "Kıyı Kahve","Bir fincanın hikâyesi","Çekirdekten fincana geçişi doğal ışıkta anlat. 30 saniyelik dikey video ve bir kapak görseli bekliyoruz.",4500,"Yeme içme")
        insertJob(db, "Rota Studio","Şehirde ilk koşu","Sabah koşusuna hazırlığı ve ayakkabının detaylarını göster. 20 saniye, dikey çekim.",6200,"Spor")
        insertJob(db, "Ada Atölye","Kil nasıl şekil alır?","Çömlek tezgâhında üretim sürecini yakın planlarla anlat. 45 saniye, ortam sesli çekim.",3800,"Tasarım")
    }
    override fun onUpgrade(db:SQLiteDatabase,oldVersion:Int,newVersion:Int) = Unit
    fun jobs() = readableDatabase.rawQuery("SELECT id, brand, title, info, budget, category FROM jobs ORDER BY id DESC",null).use { c ->
        buildList { while(c.moveToNext()) add(Job(c.getInt(0),c.getString(1),c.getString(2),c.getString(3),c.getInt(4),c.getString(5))) }
    }
    fun bids() = readableDatabase.rawQuery("SELECT job, price, note, status FROM bids",null).use { c ->
        buildMap { while(c.moveToNext()) put(c.getInt(0),Bid(c.getInt(0),c.getInt(1),c.getString(2),c.getString(3))) }
    }
    private fun insertJob(db: SQLiteDatabase, brand: String, title: String, info: String, budget: Int, category: String) {
        db.execSQL(
            "INSERT INTO jobs(brand,title,info,budget,category) VALUES(?,?,?,?,?)",
            arrayOf<Any>(brand, title, info, budget, category)
        )
    }

    fun publish(brand: String, title: String, info: String, budget: Int, category: String) =
        insertJob(writableDatabase, brand, title, info, budget, category)

    fun offer(id:Int,p:Int,n:String) = writableDatabase.execSQL("INSERT INTO bids(job,price,note) VALUES(?,?,?)",arrayOf<Any>(id,p,n))
    fun decide(id:Int,result:String) = writableDatabase.execSQL("UPDATE bids SET status=? WHERE job=? AND status='Bekliyor'",arrayOf<Any>(result,id))
    fun remove(id:Int) = writableDatabase.execSQL("DELETE FROM jobs WHERE id=?",arrayOf<Any>(id))
}
