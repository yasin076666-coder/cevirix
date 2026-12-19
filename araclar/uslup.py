"""Oyuna göre üsluplar (sokak_sozlugu.json "styles").

Telefon (OfflineSlang.kt) ve PC (pc/cevirix/sozluk.py) seçili oyunun üslubunu genel kuralların ÜSTÜNE uygular:
  sokak : GTA 6, GTA V    -> sokak ağzı, çete argosu ("kanka", "aynasızlar", İspanyolca sokak sözleri)
  asker : Call of Duty, Battlefield -> askerî telsiz dili ("Anlaşıldı", "komutanım", NATO kısaltmaları)
  yaris : F1 25, Assetto Corsa Competizione -> yarış mühendisi telsizi, yarış yönetimi ve ayar menüleri
  dovus : Mortal Kombat -> spiker sözleri ("Bitir onu!", "Kusursuz Zafer!"), bitiriş adları aynen
pre      : çeviriden önce İngilizce argo/kısaltma -> düz İngilizce (Java düzenli ifadesi, büyük/küçük harf duyarsız)
post     : çeviri motorunun Türkçesi -> üsluba uygun Türkçe (büyük/küçük harf duyarlı)
vocatives: "bro, sir, sergeant" gibi hitaplar (cümleden ayrılır, Türkçesi geri eklenir)
phrases  : bu üslupta genel sözlükten önce gelen kalıplar (İngilizce cümle -> Türkçe)
"""

K = r"(?<![\p{L}\p{N}])"   # kelime başı (Türkçe harfler dahil)
S = r"(?![\p{L}\p{N}])"    # kelime sonu


def kelime(tr, yeni):
    """Türkçe kelime değişimi; baş harfi büyük ve küçük iki kural üretir."""
    out = [[K + tr + S, yeni]]
    if tr[:1].islower():
        b = {"i": "İ", "ı": "I"}.get(tr[0], tr[0].upper()) + tr[1:]
        y = {"i": "İ", "ı": "I"}.get(yeni[0], yeni[0].upper()) + yeni[1:] if yeni else yeni
        out.append([K + b + S, y])
    return out


# =====================================================================================
# SOKAK (GTA)
# =====================================================================================
SOKAK_PRE = [
    [r"\bopps\b", "enemies"], [r"\bopp\b", "enemy"],
    [r"\b(fo|for) (sho|shizzle)\b", "for sure"], [r"\bfo real\b", "for real"],
    [r"\bdeadass\b", "seriously"], [r"\bno cap\b", "no lie"],
    [r"\bon (god|my mama|my momma|my mother|my life)\b", "i swear"],
    [r"\bbou?tta\b", "about to"],
    [r"\bshoulda\b", "should have"], [r"\bcoulda\b", "could have"], [r"\bwoulda\b", "would have"],
    [r"\bmusta\b", "must have"], [r"\bhafta\b", "have to"], [r"\boughta\b", "ought to"],
    [r"\bbetcha\b", "bet you"], [r"\b(yous|youse)\b", "you"], [r"\binnit\b", "is it not"],
    [r"(^|\s)'bout\b", "$1about"], [r"\bnaw\b", "no"], [r"\b(yessir|yessuh)\b", "yes sir"],
    [r"\b(nothin|somethin|everythin|anythin)\b", "$1g"],
    [r"\b(shawty|shorty)\b", "girl"], [r"\bwifey\b", "wife"], [r"\bbae\b", "baby"],
    [r"\bnarcs\b", "undercover cops"], [r"\bnarc\b", "undercover cop"],
    [r"\bpigs\b", "police"], [r"\bone-time\b", "police"],
    [r"\b(yayo|yeyo)\b", "cocaine"], [r"\b(kush|ganja|reefer)\b", "weed"],
    [r"\b(\d+|a few|two|three|four|five|ten|twenty|fifty|a hundred) (racks|bands)\b", "$1 thousand dollars"], [r"\b(benjamins|c-notes)\b", "hundred dollar bills"],
    [r"\bsus\b", "suspicious"], [r"\bbussin'?\b", "really good"],
    [r"\b(in|from|around|outta|out of|back to|to) the hood\b", "$1 the neighborhood"],
    [r"\bposse\b", "gang"], [r"\bheater\b", "gun"], [r"\bstrapped\b(?! for)", "armed"],
    [r"\bmerked\b", "killed"], [r"\bmerk\b", "kill"],
    [r"\b((?:i|you|he|she|we|they)(?:'m|'re|'s| am| are| is)) shook\b", "$1 scared"],
    [r"\bmy fam\b", "my family"],
    # İspanyolca sokak sözleri (Vice City / Los Santos)
    [r"\b(ay )?dios m[ií]o\b", "oh my god"], [r"\bgracias\b", "thanks"], [r"\bpor favor\b", "please"],
    [r"\blo siento\b", "sorry"], [r"\bhola\b", "hello"], [r"\badi[oó]s\b", "goodbye"],
    [r"\bqu[eé] pasa\b", "what's up"], [r"\bc[aá]llate\b", "shut up"], [r"\bv[aá]monos\b", "let's go"],
    [r"\b[aá]ndale\b", "hurry up"], [r"\bmierda\b", "shit"], [r"\bpendejos\b", "idiots"],
    [r"\bpendejo\b", "idiot"], [r"\bcabr[oó]n\b", "bastard"], [r"\bpolic[ií]a\b", "police"],
    [r"\bdinero\b", "money"], [r"\bpistola\b", "gun"], [r"\bchica\b", "girl"], [r"\bvatos\b", "guys"],
    [r"\bm[aá]s o menos\b", "more or less"], [r"\bmi casa\b", "my house"], [r"\bfamilia\b", "family"],
]

SOKAK_POST = (
    kelime("Dostum", "Kanka") + kelime("dostum", "kanka") + kelime("Ahbap", "Kanka") + kelime("ahbap", "kanka")
    + kelime("Arkadaşım", "Kanka") + kelime("arkadaşım", "kanka") + kelime("Adamım", "Kanka")
    + kelime("adamım", "kanka")
    + kelime("polis memurları", "aynasızlar") + kelime("Polisler", "Aynasızlar") + kelime("polisler", "aynasızlar")
    + kelime("polisleri", "aynasızları") + kelime("polislerin", "aynasızların")
    + kelime("polislerden", "aynasızlardan") + kelime("polislere", "aynasızlara")
    + kelime("Kahretsin", "Hassiktir") + kelime("kahretsin", "hassiktir")
    + kelime("Aman Tanrım", "Vay anasını") + kelime("Aman tanrım", "Vay anasını")
    + kelime("Aman Allah'ım", "Vay anasını")  # genel kural "Tanrım"ı önce "Allah'ım" yapar
    + kelime("Bayım", "Abi") + kelime("bayım", "abi") + kelime("Hanımefendi", "Abla")
    + kelime("hanımefendi", "abla") + kelime("Evet efendim", "Tamam abi") + kelime("efendim", "abi")
    + kelime("Ne halt", "Ne bok") + kelime("Seni pislik", "Seni şerefsiz")
)

SOKAK_HITAP = {
    "homes": "kanka", "ese": "kanka", "vato": "kanka", "hermano": "kardeşim", "amigo": "kanka",
    "mijo": "evlat", "mija": "kızım", "jefe": "patron", "g": "kanka", "my dude": "kanka", "dog": "kanka",
    "big dog": "abi", "cuh": "kanka", "blood": "kanka", "playa": "kanka", "chica": "güzelim",
    "shorty": "güzelim", "shawty": "güzelim", "sweetie": "tatlım", "darling": "sevgilim", "kiddo": "ufaklık",
    "old man": "ihtiyar", "officer": "memur bey", "partner": "ortak", "idiot": "salak", "dumbass": "salak",
    "asshole": "pislik", "bitch": "kaltak", "motherfucker": "orospu çocuğu", "fool": "salak",
    "sucka": "enayi", "sucker": "enayi", "punk": "serseri", "rookie": "çaylak", "newbie": "çaylak",
    "princess": "prenses", "gorgeous": "güzelim", "beautiful": "güzelim", "handsome": "yakışıklı",
}

# Bu üslupta genel sözlüğün önüne geçen kalıplar (genel sözlükte askerî karşılığı olanların sokak hali)
SOKAK_KALIP = [
    ("Yes sir", "Emredersin abi."), ("Yes, sir", "Emredersin abi."), ("Sir, yes sir", "Emredersin abi!"),
    ("No sir", "Yok abi."), ("No, sir", "Yok abi."), ("Thank you, sir", "Sağ ol abi."),
    ("Ma'am", "Abla."), ("Yes ma'am", "Tamam abla."), ("Yes, ma'am", "Tamam abla."),
    ("Thank you, ma'am", "Sağ ol abla."), ("Negative", "Olmaz."), ("Affirmative", "Tamamdır."),
    ("Roger", "Tamamdır."), ("Roger that", "Tamamdır."), ("Copy", "Tamamdır."), ("Copy that", "Tamamdır."),
    ("Incoming", "Geliyorlar!"), ("Contact", "Geldiler!"), ("Hostiles", "Düşmanlar!"),
    ("Move out", "Gidelim!"), ("Move, move, move", "Hadi hadi hadi!"), ("Go, go, go", "Bas bas bas!"),
    ("On me", "Benimle gelin!"), ("Fall back", "Geri çekilin!"), ("Tango down", "İndirdim!"),
    ("Target down", "İndirdim!"), ("Enemy down", "Biri gitti!"),
    ("Ay, Dios mío", "Ay Allah'ım!"), ("Dios mío", "Allah'ım!"), ("Ay, mami", "Ah güzelim."),
    ("¿Qué pasa?", "Ne haber?"), ("Qué pasa", "Ne haber?"), ("Órale", "Tamamdır!"), ("Orale", "Tamamdır!"),
    ("Ándale", "Hadi çabuk!"), ("Andale", "Hadi çabuk!"), ("Vámonos", "Gidelim!"), ("Vamonos", "Gidelim!"),
    ("Cállate", "Kapa çeneni!"), ("Callate", "Kapa çeneni!"), ("Mierda", "Siktir!"), ("Puta madre", "Hassiktir!"),
    ("Chingado", "Hassiktir!"), ("No mames", "Hadi canım!"), ("Ese", "Kanka."), ("Simón", "Aynen."),
    ("Gracias", "Sağ ol."), ("Muchas gracias", "Çok sağ ol."), ("De nada", "Bir şey değil."),
    ("Mi familia", "Ailem."), ("Mi amor", "Aşkım."), ("Mi hermano", "Kardeşim."), ("Hermano", "Kardeşim."),
    ("Mi casa es su casa", "Evim evindir."), ("Adiós", "Hoşça kal."), ("Adios", "Hoşça kal."),
    ("Hasta luego", "Görüşürüz."), ("Hasta la vista", "Görüşürüz."), ("Buenas noches", "İyi geceler."),
    ("Buenos días", "Günaydın."), ("Buenos dias", "Günaydın."), ("Lo siento", "Üzgünüm."),
    ("Perdón", "Pardon."), ("Perdon", "Pardon."), ("Claro", "Tabii."), ("Claro que sí", "Tabii ki."),
    ("Vámonos, rápido", "Hadi, çabuk gidelim!"), ("Rápido", "Çabuk!"), ("Rapido", "Çabuk!"),
    ("La policía", "Polis!"), ("Policía", "Polis!"), ("Pinche policía", "Siktiğimin polisi!"),
    ("Hijo de puta", "Orospu çocuğu!"), ("Cabrón", "Şerefsiz!"), ("Pendejo", "Salak!"),
    ("Setup", "Hazırlık"),  # soygun hazırlık görevi (başka oyunda "Kurulum")
]

# =====================================================================================
# ASKER (Call of Duty, Battlefield)
# =====================================================================================
ASKER_PRE = [
    [r"\btangos\b", "enemies"], [r"\btango\b", "enemy"],
    [r"\bhostiles\b", "enemies"], [r"\bhostile\b", "enemy"],
    [r"\bbogeys\b", "enemy aircraft"], [r"\bbogey\b", "enemy aircraft"],
    [r"\bbandits\b", "enemy fighters"], [r"\bbandit\b", "enemy fighter"],
    [r"\boscar mike\b", "on the move"], [r"\bcharlie mike\b", "continue the mission"],
    [r"\bsolid copy\b", "understood"], [r"\b(copy that|roger that|roger|wilco)\b", "understood"],
    [r"^copy\b", "understood"], [r"^affirmative\b", "yes"], [r"^negative\b", "no"],
    [r"\bthat'?s (an )?affirmative\b", "yes"], [r"\bthat'?s (a )?negative\b", "no"],
    [r"\bexfil(tration)?\b", "extraction"], [r"\binfil(tration)?\b", "insertion"],
    [r"\blz\b", "landing zone"], [r"\bhvts\b", "high value targets"], [r"\bhvt\b", "high value target"],
    [r"\bkia\b", "killed in action"], [r"\brtb\b", "return to base"],
    [r"\bsitrep\b", "situation report"], [r"\bmedevac\b", "medical evacuation"],
    [r"\bcasevac\b", "casualty evacuation"], [r"\bao\b", "area of operations"],
    [r"\bfob\b", "forward operating base"], [r"\bieds\b", "roadside bombs"], [r"\bied\b", "roadside bomb"],
    [r"\bfrags\b", "grenades"], [r"\bfrag\b", "grenade"], [r"\bnades\b", "grenades"], [r"\bnade\b", "grenade"],
    [r"\bklicks\b", "kilometers"], [r"\bklick\b", "kilometer"],
    [r"\blmgs?\b", "light machine gun"], [r"\bsmgs?\b", "submachine gun"], [r"\bdmrs?\b", "marksman rifle"],
    [r"\bcqb\b", "close quarters combat"], [r"\bcomms\b", "communications"], [r"\bintel\b", "intelligence"],
    [r"\bon our six\b", "behind us"], [r"\bon your six\b", "behind you"], [r"\bon my six\b", "behind me"],
    [r"\bmags\b", "magazines"], [r"\bmag\b", "magazine"], [r"\bsarge\b", "sergeant"],
    [r"\bhooah\b", "yes"], [r"\boorah\b", "yes"], [r"\bhoorah\b", "yes"],
    [r"\bover and out\b", "end of transmission"],
    [r"\bwheels up\b", "taking off"], [r"\bboots on the ground\b", "troops on the ground"],
    [r"\bdanger close\b", "very close to our position"], [r"\bweapons free\b", "you are free to fire"],
    [r"\bweapons tight\b", "fire only at confirmed targets"], [r"\bweapons hold\b", "do not fire"],
    [r"\bcheck your fire\b", "watch your fire"], [r"\bgo loud\b", "start shooting"],
    [r"\bstay frosty\b", "stay alert"], [r"\bfrosty\b", "alert"],
]

ASKER_POST = (
    kelime("Evet efendim", "Emredersiniz komutanım") + kelime("Hayır efendim", "Hayır komutanım")
    + kelime("efendim", "komutanım") + kelime("Bayım", "Komutanım") + kelime("bayım", "komutanım")
    + kelime("Hanımefendi", "Komutanım") + kelime("hanımefendi", "komutanım")
    + kelime("roket atar", "roketatar") + kelime("arkadaş ateşi", "dost ateşi")
    + kelime("Ahbap", "Dostum") + kelime("ahbap", "dostum")
)

ASKER_HITAP = {
    "sir": "komutanım", "ma'am": "komutanım", "maam": "komutanım", "commander": "komutanım",
    "soldier": "asker", "marine": "asker", "private": "er", "corporal": "onbaşım", "sergeant": "çavuşum",
    "sarge": "çavuşum", "staff sergeant": "çavuşum", "gunny": "çavuşum", "lieutenant": "teğmenim",
    "lt": "teğmenim", "captain": "yüzbaşım", "cap": "yüzbaşım", "major": "binbaşım", "colonel": "albayım",
    "general": "paşam", "admiral": "amiralim", "chief": "şefim", "doc": "doktor", "medic": "sıhhiyeci",
    "rookie": "acemi", "son": "evlat", "kid": "evlat", "boys": "beyler", "gentlemen": "beyler",
    "people": "millet", "guys": "beyler", "brother": "kardeşim",
    "man": "dostum", "bro": "kardeşim", "dude": "dostum", "buddy": "dostum", "pal": "dostum", "mate": "dostum",
    "homie": "kardeşim", "friend": "dostum", "my friend": "dostum", "old friend": "eski dostum",
}

RUTBELER = [  # (İngilizce hitap, Türkçe hitap)
    ("sir", "komutanım"), ("ma'am", "komutanım"), ("sergeant", "çavuşum"), ("captain", "yüzbaşım"),
    ("lieutenant", "teğmenim"), ("major", "binbaşım"), ("colonel", "albayım"), ("general", "paşam"),
    ("commander", "komutanım"), ("corporal", "onbaşım"), ("admiral", "amiralim"),
]
RUTBE_KALIPLARI = [  # (İngilizce biçimler, Türkçe) — {r}: hitap
    (["Yes, {R}", "Yes {R}", "{R}, yes {R}", "Yes, {R}!"], "Emredersiniz {r}!"),
    (["No, {R}", "No {R}", "Negative, {R}"], "Hayır {r}."),
    (["Thank you, {R}", "Thanks, {R}"], "Sağ olun {r}."),
    (["Understood, {R}", "Roger that, {R}", "Roger, {R}", "Copy that, {R}", "Copy, {R}", "Got it, {R}"],
     "Anlaşıldı {r}."),
    (["On it, {R}", "Right away, {R}", "Will do, {R}", "On my way, {R}"], "Hemen {r}!"),
    (["Ready, {R}", "I'm ready, {R}", "We're ready, {R}"], "Hazırız {r}!"),
    (["Sorry, {R}", "My apologies, {R}"], "Özür dilerim {r}."),
    (["Good to see you, {R}"], "Sizi gördüğüme sevindim {r}."),
    (["Are you okay, {R}?", "You alright, {R}?", "You okay, {R}?"], "İyi misiniz {r}?"),
    (["What are your orders, {R}?", "Orders, {R}?"], "Emirleriniz nedir {r}?"),
    (["Awaiting orders, {R}", "Awaiting your orders, {R}"], "Emirlerinizi bekliyoruz {r}."),
    (["{R}, we have a problem", "{R}, we've got a problem"], "{R}, bir sorunumuz var."),
    (["{R}, they're coming", "{R}, they are coming", "{R}, here they come"], "{R}, geliyorlar!"),
    (["{R}, I'm hit", "{R}, I've been hit"], "{R}, vuruldum!"),
    (["{R}, we need to move", "{R}, we have to move", "{R}, we gotta move"], "{R}, hareket etmemiz lazım!"),
    (["{R}, look", "{R}, look at this"], "{R}, şuna bakın."),
    (["Good job, {R}", "Nice work, {R}"], "İyi iş {r}."),
    (["After you, {R}"], "Önden buyurun {r}."),
    (["Permission to speak, {R}?", "Permission to speak freely, {R}?"], "Konuşma izni istiyorum {r}."),
    (["Request permission, {R}"], "İzninizi istiyorum {r}."),
    (["All clear, {R}", "Area clear, {R}", "Clear, {R}"], "Bölge temiz {r}."),
    (["Target down, {R}", "Target eliminated, {R}"], "Hedef etkisiz {r}."),
    (["In position, {R}", "We're in position, {R}"], "Mevzideyiz {r}."),
    (["Standing by, {R}"], "Emrinizi bekliyoruz {r}."),
    (["Hold on, {R}", "Wait, {R}"], "Bekleyin {r}!"),
    (["Welcome back, {R}"], "Tekrar hoş geldiniz {r}."),
    (["Over here, {R}"], "Buradayız {r}!"),
]

# Bu üslupta genel sözlüğün önüne geçen kalıplar
ASKER_KALIP = [
    ("Affirmative", "Olumlu."), ("Negative", "Olumsuz."), ("Roger", "Anlaşıldı."), ("Roger that", "Anlaşıldı."),
    ("Copy", "Anlaşıldı."), ("Copy that", "Anlaşıldı."), ("Solid copy", "Net anlaşıldı."), ("Wilco", "Anlaşıldı, uygulanıyor."),
    ("Over", "Tamam."), ("Over and out", "Tamam, kapatıyorum."), ("Hooah", "Hu-ah!"), ("Oorah", "Hu-ah!"),
    ("Oscar Mike", "Harekete geçiyoruz."), ("We're Oscar Mike", "Harekete geçtik."), ("Charlie Mike", "Göreve devam."),
    ("Tango down", "Hedef indirildi."), ("Tangos down", "Hedefler indirildi."), ("Two tangos", "İki düşman."),
    ("Ma'am", "Komutanım."), ("Sir", "Komutanım."), ("Sir?", "Komutanım?"), ("Sir!", "Komutanım!"),
    ("At ease", "Rahat!"), ("Attention", "Hazır ol!"), ("Ten-hut", "Hazır ol!"), ("Dismissed", "Dağılabilirsiniz."),
    ("Fall in", "Sıraya gir!"), ("Stand down", "Ateşi kesin, geri durun."), ("As you were", "Devam edin."),
    ("Wheels up", "Kalkıyoruz!"), ("Wheels up in five", "Beş dakikaya kalkıyoruz!"),
    ("Boots on the ground", "Sahadayız."), ("LZ is hot", "İniş bölgesi sıcak, ateş altında!"),
    ("The LZ is hot", "İniş bölgesi ateş altında!"), ("Hot LZ", "Sıcak iniş bölgesi!"),
    ("Danger close", "Çok yakın, dikkat!"), ("Fire for effect", "Etkili atış başlasın!"),
    ("Weapons free", "Ateş serbest!"), ("Weapons hot", "Silahlar hazır, ateş serbest!"),
    ("Weapons tight", "Sadece teyitli hedefe ateş!"), ("Weapons hold", "Ateş etmeyin!"),
    ("Check your fire", "Ateşinize dikkat, dost var!"), ("Check fire", "Ateşinize dikkat!"),
    ("Stay frosty", "Tetikte kalın."), ("Stay sharp", "Gözünüzü dört açın."), ("Eyes up", "Gözler yukarı!"),
    ("Eyes open", "Gözünüzü açın."), ("Heads up", "Dikkat!"), ("Look alive", "Uyanık olun!"),
    ("Hold the line", "Hattı tutun!"), ("Dig in", "Mevzilenin!"), ("Fix bayonets", "Süngü tak!"),
    ("Sitrep", "Durum raporu!"), ("Give me a sitrep", "Bana durum raporu ver."), ("Sitrep, now", "Durum raporu, hemen!"),
    ("Exfil", "Tahliye."), ("Exfil is go", "Tahliye başladı!"), ("Exfil now", "Hemen tahliye!"),
    ("Get to exfil", "Tahliye noktasına git!"), ("Infil", "Sızma."), ("Go loud", "Sessizlik bitti, ateş!"),
    ("We're going loud", "Sessizliği bozuyoruz!"), ("Going dark", "Telsizi kapatıyorum."),
    ("Bravo Zulu", "Tebrikler, harika iş."), ("Good effect on target", "Hedef vuruldu, etkili."),
    ("Splash", "İsabet!"), ("Splash one", "Bir hedef düştü!"), ("Splash two", "İki hedef düştü!"),
    ("Guns, guns, guns", "Ateş, ateş, ateş!"), ("Fox two", "Füze atıldı!"), ("Fox three", "Füze atıldı!"),
    ("Bandit", "Düşman uçağı!"), ("Bandits", "Düşman uçakları!"), ("Bogey", "Tanımsız hava aracı!"),
    ("Bogeys inbound", "Tanımsız hava araçları geliyor!"), ("Bandits inbound", "Düşman uçakları geliyor!"),
    ("Medic", "Sıhhiye!"), ("Medic!", "Sıhhiye!"), ("Corpsman", "Sıhhiye!"), ("Corpsman up", "Sıhhiye, buraya!"),
    ("Man down", "Yaralı var!"), ("Soldier down", "Asker yaralı!"), ("Friendly fire", "Dost ateşi!"),
    ("Friendlies", "Dost birlik!"), ("Friendly", "Dost!"), ("Contact", "Temas!"), ("Contact front", "Önde temas!"),
    ("Contact rear", "Arkada temas!"), ("Contact left", "Solda temas!"), ("Contact right", "Sağda temas!"),
    ("Hostiles", "Düşmanlar!"), ("Incoming", "Mermi geliyor, eğil!"), ("Incoming!", "Mermi geliyor, eğil!"),
    ("Move out", "İleri marş!"), ("Move, move, move", "Hareket, hareket, hareket!"), ("Go, go, go", "İleri, ileri, ileri!"),
    ("On me", "Bana katılın!"), ("Rally on me", "Bende toplanın!"), ("Form up", "Toplanın!"),
    ("Taking fire", "Ateş altındayız!"), ("Taking fire!", "Ateş altındayız!"),
    ("You're good", "İyisin, toparlandın."), ("Cracked", "Zırhı kırıldı!"),
    # menü: GTA'da başka anlama gelen silah/sınıf sözcükleri yalnız bu üslupta
    ("Handling", "Kullanım"), ("Stock", "Dipçik"), ("Assault", "Taarruz"), ("Engineer", "İstihkâmcı"),
    ("Support", "Destek"), ("Recon", "Keşif"),
]


# =====================================================================================
# YARIŞ (F1 25, Assetto Corsa Competizione)
# =====================================================================================
YARIS_PRE = []

# "pit" çeviri motorunda "çukur" olur (pit/pit yolu oyun terimleriyle de korunur)
YARIS_POST = kelime("çukur durağı", "pit stop") + kelime("çukur şeridi", "pit yolu") + kelime("çukura", "pite") \
    + kelime("çukurdan", "pitten") + kelime("çukur", "pit") + kelime("güvenlik arabası", "güvenlik aracı") \
    + kelime("fren önyargısı", "fren dengesi") + kelime("kutup pozisyonu", "pole pozisyonu")

YARIS_HITAP = {}

YARIS_KALIP = [
    # yarış mühendisi telsizi
    ("Box, box", "Pite gir, pite gir!"), ("Box box box", "Pite gir!"), ("Box this lap", "Bu tur pite gir."),
    ("Box this lap, box this lap", "Bu tur pite gir, bu tur pite gir."), ("Box now", "Hemen pite gir!"),
    ("Box next lap", "Gelecek tur pite gir."), ("Box, box, box", "Pite gir!"), ("Stay out", "Pistte kal."),
    ("Stay out, stay out", "Pistte kal, pistte kal!"), ("We're staying out", "Pistte kalıyoruz."),
    ("Push now", "Şimdi yüklen!"), ("Push, push", "Yüklen, yüklen!"), ("Keep pushing", "Yüklenmeye devam et."),
    ("Full push", "Sonuna kadar yüklen!"), ("Push to the end", "Sonuna kadar yüklen!"),
    ("Bring it home", "Arabayı eve getir."), ("Bring the car home", "Arabayı eve getir."),
    ("Manage your tyres", "Lastiklerini koru."), ("Look after your tyres", "Lastiklerine dikkat et."),
    ("Look after the tyres", "Lastiklere dikkat et."), ("Tyres are getting old", "Lastikler eskiyor."),
    ("Lift and coast", "Gazı erken bırak, süzül."), ("Save fuel", "Yakıt tasarrufu yap."),
    ("We need to save fuel", "Yakıt tasarrufu yapmamız lazım."), ("Fuel is critical", "Yakıt kritik seviyede."),
    ("Gap is closing", "Fark kapanıyor."), ("The gap is closing", "Fark kapanıyor."),
    ("Car behind is faster", "Arkadaki araç daha hızlı."), ("Defend your position", "Pozisyonunu savun."),
    ("Defend", "Savun!"), ("Attack", "Atak yap!"), ("Overtake", "Sollama"), ("Overtake mode", "Sollama modu"),
    ("Use your overtake button", "Sollama düğmesini kullan."), ("DRS enabled", "DRS açık."),
    ("DRS is enabled", "DRS açık."), ("DRS disabled", "DRS kapalı."), ("DRS is disabled", "DRS kapalı."),
    ("DRS available", "DRS kullanılabilir."), ("Rain expected", "Yağmur bekleniyor."),
    ("Rain incoming", "Yağmur geliyor."), ("You have a puncture", "Lastiğin patladı!"), ("Puncture", "Lastik patladı!"),
    ("It's lights out and away we go", "Işıklar söndü, yarış başladı!"), ("Lights out", "Işıklar söndü!"),
    ("One lap to go", "Son 1 tur."),
    # yarış yönetimi ve bayraklar
    ("Safety car", "Güvenlik aracı"), ("Safety car deployed", "Güvenlik aracı piste çıktı."),
    ("Safety car in this lap", "Güvenlik aracı bu tur pite giriyor."), ("Safety car ending", "Güvenlik aracı dönemi bitiyor."),
    ("Virtual safety car", "Sanal güvenlik aracı"), ("Virtual safety car deployed", "Sanal güvenlik aracı devrede."),
    ("Virtual safety car ending", "Sanal güvenlik aracı bitiyor."), ("Yellow flag", "Sarı bayrak"),
    ("Yellow flags", "Sarı bayraklar"), ("Double yellow flags", "Çift sarı bayrak"), ("Blue flag", "Mavi bayrak"),
    ("Blue flags", "Mavi bayraklar"), ("Red flag", "Kırmızı bayrak"), ("Green flag", "Yeşil bayrak"),
    ("White flag", "Beyaz bayrak"), ("Black flag", "Siyah bayrak"), ("Chequered flag", "Damalı bayrak"),
    ("Checkered flag", "Damalı bayrak"), ("Track clear", "Pist temiz."), ("Track limits", "Pist sınırları"),
    ("Track limits warning", "Pist sınırı uyarısı"), ("Corner cutting warning", "Viraj kesme uyarısı"),
    ("Lap invalidated", "Tur geçersiz sayıldı."), ("Lap time deleted", "Tur süresi silindi."),
    ("Invalid lap", "Geçersiz tur"), ("Penalty", "Ceza"), ("Time penalty", "Zaman cezası"),
    ("5 second time penalty", "5 saniye zaman cezası"), ("5 second penalty", "5 saniye ceza"),
    ("10 second penalty", "10 saniye ceza"), ("Drive-through penalty", "Pitten geçiş cezası"),
    ("Drive through penalty", "Pitten geçiş cezası"), ("Stop and go penalty", "Dur-kalk cezası"),
    ("Stop-go penalty", "Dur-kalk cezası"), ("Serve penalty", "Cezayı çek"), ("Penalty served", "Ceza tamamlandı"),
    ("Give back position", "Pozisyonu geri ver"), ("Give the position back", "Pozisyonu geri ver."),
    ("Slow down", "Yavaşla!"), ("Warning", "Uyarı"), ("Disqualified", "Diskalifiye"), ("Retired", "Yarış dışı"),
    ("DNF", "Bitiremedi"), ("Collision", "Çarpışma"), ("Unsafe release", "Güvensiz pit çıkışı"),
    ("Ignoring blue flags", "Mavi bayrağa uymama"), ("Speeding in the pit lane", "Pit yolunda hız ihlali"),
    ("Pit lane speeding", "Pit yolunda hız ihlali"),
    # pit
    ("Pit stop", "Pit stop"), ("Pit lane", "Pit yolu"), ("Pit entry", "Pit girişi"), ("Pit exit", "Pit çıkışı"),
    ("Pit lane open", "Pit yolu açık"), ("Pit lane closed", "Pit yolu kapalı"), ("Pit wall", "Pit duvarı"),
    ("Pit limiter", "Pit hız sınırlayıcısı"), ("Pit limiter on", "Pit hız sınırlayıcısı açık"),
    ("Pit limiter off", "Pit hız sınırlayıcısı kapalı"), ("Pit window open", "Pit penceresi açık"),
    ("Pit window opens", "Pit penceresi açılıyor"), ("Pit window closed", "Pit penceresi kapandı"),
    ("Mandatory pit stop", "Zorunlu pit stop"), ("Mandatory pit stop served", "Zorunlu pit stop tamamlandı"),
    ("Pit strategy", "Pit stratejisi"), ("Driver swap", "Pilot değişimi"), ("Refuel", "Yakıt ikmali"),
    ("Fuel to add", "Eklenecek yakıt"), ("Tyre set", "Lastik seti"), ("Change tyres", "Lastik değiştir"),
    ("Change brakes", "Frenleri değiştir"), ("Brake pads", "Fren balataları"), ("Repair bodywork", "Kaportayı onar"),
    ("Repair suspension", "Süspansiyonu onar"), ("Return to pits", "Pite dön"), ("Return to garage", "Garaja dön"),
    # yarış ve süre
    ("Formation lap", "Isınma turu"), ("Rolling start", "Hareketli start"), ("Standing start", "Duran start"),
    ("Fastest lap", "En hızlı tur"), ("New fastest lap", "Yeni en hızlı tur!"), ("Best lap", "En iyi tur"),
    ("Lap time", "Tur süresi"), ("Last lap time", "Son tur süresi"), ("Lap", "Tur"), ("Laps", "Tur"),
    ("Purple sector", "Mor sektör (en hızlı)"), ("Green sector", "Yeşil sektör (kişisel en iyi)"),
    ("Sector 1", "1. sektör"), ("Sector 2", "2. sektör"), ("Sector 3", "3. sektör"), ("Gap", "Fark"),
    ("Interval", "Ara fark"), ("Leader", "Lider"), ("Pole position", "Pole pozisyonu"), ("Pole", "Pole"),
    ("Grid", "Grid"), ("Starting grid", "Start dizilişi"), ("Grid penalty", "Grid cezası"),
    ("Parc fermé", "Kapalı park (parc fermé)"), ("Podium", "Podyum"), ("Race winner", "Yarış galibi"),
    ("Points", "Puan"), ("Standings", "Puan durumu"), ("Results", "Sonuçlar"), ("Classification", "Sonuç sıralaması"),
    ("Drivers' Championship", "Pilotlar Şampiyonası"), ("Constructors' Championship", "Takımlar Şampiyonası"),
    ("Teammate", "Takım arkadaşı"), ("Rival", "Rakip"), ("Safety Rating", "Güvenlik puanı"),
    ("Racecraft", "Yarış ustalığı"), ("Consistency", "İstikrar"), ("Track Competence", "Pist yetkinliği"),
    ("Pace", "Tempo"),
    # seans ve menüler
    ("Practice", "Antrenman"), ("Free Practice", "Serbest antrenman"), ("Qualifying", "Sıralama turları"),
    ("One-Shot Qualifying", "Tek tur sıralama"), ("Short Qualifying", "Kısa sıralama"),
    ("Sprint Qualifying", "Sprint sıralaması"), ("Sprint Shootout", "Sprint sıralaması"), ("Sprint", "Sprint"),
    ("Feature Race", "Ana yarış"), ("Endurance", "Dayanıklılık yarışı"), ("Time Trial", "Zamana karşı"),
    ("Hotlap", "Hızlı tur"), ("Hotstint", "Hızlı stint"), ("Championship", "Şampiyona"), ("Career", "Kariyer"),
    ("Driver Career", "Pilot kariyeri"), ("My Team", "Takımım"), ("Race Weekend", "Yarış hafta sonu"),
    ("Weekend", "Yarış hafta sonu"), ("Season", "Sezon"), ("Contract", "Sözleşme"),
    ("Research and Development", "Ar-Ge"), ("Facilities", "Tesisler"), ("Upgrades", "Geliştirmeler"),
    ("Restart session", "Seansı yeniden başlat"), ("Restart race", "Yarışı yeniden başlat"),
    ("Retire", "Yarışı bırak"), ("Go to track", "Piste çık"), ("Drive", "Sür"),
    ("Assists", "Sürüş yardımları"), ("Driving assists", "Sürüş yardımları"), ("Steering assist", "Direksiyon yardımı"),
    ("Braking assist", "Fren yardımı"), ("Racing line", "Yarış çizgisi"), ("Automatic gearbox", "Otomatik vites"),
    ("Manual gearbox", "Manuel vites"), ("Flashback", "Flashback (geri sarma)"),
    # araç ayarı
    ("Setup", "Ayar"), ("Setups", "Ayarlar"), ("Car Setup", "Araç ayarı"), ("Dry setup", "Kuru zemin ayarı"),
    ("Wet setup", "Islak zemin ayarı"), ("Garage", "Garaj"), ("Tyres", "Lastikler"), ("Tires", "Lastikler"),
    ("Tyre wear", "Lastik aşınması"), ("Tyre temperature", "Lastik sıcaklığı"), ("Tyre pressure", "Lastik basıncı"),
    ("Tyre pressures", "Lastik basınçları"), ("Soft", "Yumuşak"), ("Medium", "Orta"), ("Hard", "Sert"),
    ("Softs", "Yumuşak lastikler"), ("Mediums", "Orta lastikler"), ("Hards", "Sert lastikler"),
    ("Intermediate", "Ara lastik"), ("Intermediates", "Ara lastikler"), ("Wet", "Yağmur lastiği"),
    ("Full wet", "Yağmur lastiği"), ("Wets", "Yağmur lastikleri"), ("Dry", "Kuru"), ("Brakes", "Frenler"),
    ("Brake bias", "Fren dengesi"), ("Brake balance", "Fren dengesi"), ("Brake pressure", "Fren basıncı"),
    ("Brake ducts", "Fren hava kanalları"), ("Traction control", "Çekiş kontrolü"), ("Engine map", "Motor haritası"),
    ("Engine mode", "Motor modu"), ("Fuel", "Yakıt"), ("Fuel load", "Yakıt yükü"), ("Fuel mix", "Yakıt karışımı"),
    ("Fuel per lap", "Tur başına yakıt"), ("Strategy", "Strateji"), ("Aerodynamics", "Aerodinamik"),
    ("Front wing", "Ön kanat"), ("Rear wing", "Arka kanat"), ("Downforce", "Yere basma kuvveti"),
    ("Suspension", "Süspansiyon"), ("Suspension geometry", "Süspansiyon geometrisi"), ("Ride height", "Yerden yükseklik"),
    ("Anti-roll bar", "Viraj demiri"), ("Anti-roll bars", "Viraj demirleri"), ("Front anti-roll bar", "Ön viraj demiri"),
    ("Rear anti-roll bar", "Arka viraj demiri"), ("Camber", "Kamber"), ("Toe", "Toe (rot ayarı)"), ("Caster", "Kaster"),
    ("Dampers", "Amortisörler"), ("Bump", "Sıkışma (bump)"), ("Rebound", "Geri dönüş (rebound)"),
    ("Bump stop", "Süspansiyon takozu"), ("Bump stops", "Süspansiyon takozları"), ("Springs", "Yaylar"),
    ("Wheel rate", "Tekerlek yay sertliği"), ("Differential", "Diferansiyel"), ("Preload", "Ön yük"),
    ("Mechanical grip", "Mekanik yol tutuş"), ("Electronics", "Elektronik"), ("Transmission", "Şanzıman"),
    ("Gearbox", "Vites kutusu"), ("Damage", "Hasar"), ("Front wing damage", "Ön kanat hasarı"),
    ("Engine failure", "Motor arızası"), ("Brake failure", "Fren arızası"), ("Weather", "Hava durumu"),
    ("Track temperature", "Pist sıcaklığı"), ("Air temperature", "Hava sıcaklığı"), ("Track grip", "Pist tutuşu"),
    ("Ignition", "Kontak"), ("Starter", "Marş"), ("Headlights", "Farlar"), ("Wipers", "Silecekler"),
    ("Rain lights", "Yağmur lambası"), ("Indicators", "Sinyaller"),
] + [(f"Practice {n}", f"{n}. antrenman") for n in range(1, 4)] \
  + [(f"Free Practice {n}", f"{n}. serbest antrenman") for n in range(1, 4)] \
  + [(f"Qualifying {n}", f"{n}. sıralama turu") for n in range(1, 4)] \
  + [(b.format(n=n), f"{n}. sıradasın.") for n in range(1, 23)
     for b in ("You're P{n}", "You are P{n}", "We're P{n}", "Currently P{n}")] \
  + [(b.format(n=n), f"{n} tur kaldı.") for n in range(2, 80)
     for b in ("{n} laps to go", "{n} laps remaining", "{n} laps left")] \
  + [(f"Box in {n} laps", f"{n} tur sonra pite gir.") for n in range(2, 10)]

# =====================================================================================
# DÖVÜŞ (Mortal Kombat)
# =====================================================================================
SIRA = ["Birinci", "İkinci", "Üçüncü", "Dördüncü", "Beşinci"]
DOVUS_PRE = []
DOVUS_POST = []

DOVUS_HITAP = {
    "mortal": "ölümlü", "champion": "şampiyon", "warrior": "savaşçı", "fool": "aptal",
    "my lord": "lordum", "my queen": "kraliçem", "emperor": "imparatorum", "my emperor": "imparatorum",
}

# bitiriş ve hareket adları oyuncuların bildiği gibi İngilizce kalır
DOVUS_KALIP = [
    ("Fight", "Dövüş!"), ("Finish him", "Bitir onu!"), ("Finish her", "Bitir onu!"), ("Finish them", "Bitir onları!"),
    ("Flawless Victory", "Kusursuz Zafer!"), ("Flawless", "Kusursuz!"), ("Final Round", "Son Raunt"),
    ("Last Round", "Son Raunt"), ("Fatality", "Fatality!"), ("Brutality", "Brutality!"), ("Animality", "Animality!"),
    ("Babality", "Babality!"), ("Friendship", "Friendship!"), ("Mercy", "Mercy!"), ("Faction Kill", "Faction Kill!"),
    ("Fatal Blow", "Fatal Blow!"), ("Krushing Blow", "Krushing Blow!"), ("Flawless Block", "Flawless Block!"),
    ("X-Ray", "X-Ray!"), ("Excellent", "Mükemmel!"), ("Outstanding", "Olağanüstü!"), ("Superb", "Harika!"),
    ("Well done", "Aferin!"), ("Impressive", "Etkileyici!"), ("Perfect", "Kusursuz!"),
    ("Test Your Might", "Gücünü Sına!"), ("Test Your Luck", "Şansını Dene!"), ("Test Your Sight", "Gözünü Sına!"),
    ("Choose Your Destiny", "Kaderini Seç"), ("Choose Your Fighter", "Dövüşçünü Seç"),
    ("Select Your Fighter", "Dövüşçünü Seç"), ("Get over here", "Gel buraya!"), ("You Win", "Kazandın!"),
    ("You Lose", "Kaybettin!"), ("Draw", "Berabere"), ("Double KO", "Çifte nakavt"), ("Time Over", "Süre doldu"),
    ("Time Up", "Süre doldu"), ("Rematch", "Rövanş"), ("Character Select", "Karakter seçimi"),
    ("Combo", "Kombo"), ("Breaker", "Breaker (kombo kırma)"), ("Throw", "Fırlatma"), ("Block", "Blok"),
    ("Variations", "Varyasyonlar"), ("Custom Variations", "Özel varyasyonlar"), ("Kustomize", "Kişiselleştir"),
    ("Story Mode", "Hikâye modu"), ("Fatality Tutorial", "Fatality eğitimi"), ("Towers of Time", "Zaman Kuleleri"),
    ("Klassic Towers", "Klasik Kuleler"), ("Living Towers", "Canlı Kuleler"), ("The Krypt", "Krypt (mahzen)"),
    ("Krypt", "Krypt (mahzen)"), ("Kombat League", "Kombat Ligi"), ("Ranked", "Dereceli"),
    ("Local Versus", "Yerel karşılaşma"),
] + [(f"Round {n}", f"{n}. Raunt") for n in range(1, 6)] \
  + [(f"Round {e}", f"{SIRA[i]} Raunt") for i, e in enumerate(["One", "Two", "Three", "Four", "Five"])]
