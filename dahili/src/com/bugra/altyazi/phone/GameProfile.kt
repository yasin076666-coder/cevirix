package com.bugra.altyazi.phone

/** Desteklenen oyunlar: altyazı yeri, Gemini'ye oyun bilgisi, çevrilmeyecek adlar ve oyuna özel okuyucular. */
enum class GameProfile(
    val id: String,
    val title: String,
    val roiTop: Int,
    val roiBottom: Int,
    /** Gemini'ye verilen oyun ve üslup notu. */
    val note: String,
    /** Çevrilmeden kalacak adlar (satır satır). */
    val terms: String,
    /** GTA 6 oyun içi telefon ve harita kartı okuyucusu. */
    val gtaPhone: Boolean,
    /** Menü/görev balonlarında okunmayacak sabit arayüz köşeleri (sol, üst, sağ, alt; 0–1). */
    val hudZones: List<FloatArray>,
    /** İnternetsiz sözlükte kullanılacak üslup (sokak_sozlugu.json "styles"); boş: yalnız genel kurallar. */
    val style: String,
    /** Görev tarifi balonunun yeri: sol, üst, sağ, en alt (0–1); oyunun arayüzüyle çakışmayan boş bölge. */
    val guideBox: FloatArray,
    /** Görev adının çıktığı bölge (sol, üst, sağ, alt; yazının ortası bu bölgede olmalı); null: ekranın her yeri. */
    val titleZone: FloatArray? = null,
) {
    GTA6(
        "gta6", "GTA 6", 72, 96,
        "Oyun: GTA 6 (Vice City, Leonida; Lucia ve Jason). Doğal Türk sokak dili, yerinde küfür.",
        Glossary.DEFAULT, true,
        listOf(floatArrayOf(0f, 0.70f, 0.24f, 1f), floatArrayOf(0.72f, 0.84f, 1f, 1f), floatArrayOf(0.78f, 0f, 1f, 0.12f)),
        "sokak", floatArrayOf(0.015f, 0.20f, 0.31f, 0.66f),
    ),
    GTA5(
        "gta5", "GTA V", 74, 96,
        "Oyun: GTA V (Los Santos, Blaine County; Michael, Franklin, Trevor). Doğal Türk sokak ve çete dili, yerinde küfür.",
        """Michael
Franklin
Trevor
Lamar
Lester
Jimmy
Tracey
Amanda
Chop
Ron
Wade
Simeon
Devin Weston
Los Santos
Blaine County
Sandy Shores
Paleto Bay
Vinewood
Grove Street
Mount Chiliad
LSPD
FIB
IAA
Merryweather
Ammu-Nation
Los Santos Customs
Ballas
Families
Vagos
Lost MC""", false,
        listOf(floatArrayOf(0f, 0.70f, 0.24f, 1f), floatArrayOf(0.72f, 0.84f, 1f, 1f), floatArrayOf(0.80f, 0f, 1f, 0.14f)),
        "sokak", floatArrayOf(0.015f, 0.22f, 0.31f, 0.66f),
        floatArrayOf(0.5f, 0.55f, 1f, 1f), // GTA V görev adını sağ altta büyük yazıyla gösterir
    ),
    COD(
        "cod", "Call of Duty", 70, 93,
        "Oyun: Call of Duty. Askerî operasyon ve telsiz dili: kısa, net, emir kipinde. Rütbeleri ve askerî terimleri Türk Silahlı Kuvvetleri'nde kullanıldığı gibi yaz (Sergeant=Çavuş, Captain=Yüzbaşı, Lieutenant=Teğmen, Colonel=Albay, General=General). Sokak argosu yok ama askerlerin küfürlerini yumuşatma.",
        """Price
Soap
Ghost
Gaz
Roach
Shepherd
Makarov
Laswell
Farah
Alex
Nikolai
Graves
Kate Laswell
Task Force 141
Shadow Company
KorTac
Konni
Al-Qatala
Warzone
Verdansk
Urzikstan
Al Mazrah
Zakhaev
Black Ops
Mason
Woods
Hudson
Adler
Perseus
Lazar
Kingsley
Polina
Petrova
Wade Jackson
Lucas Riggs
Richter
Freisinger
Valeria
Alejandro
Vargas
Rodolfo
Hassan
Los Vaqueros
Las Almas""", false,
        listOf(floatArrayOf(0f, 0f, 0.22f, 0.30f), floatArrayOf(0.74f, 0.82f, 1f, 1f), floatArrayOf(0.80f, 0f, 1f, 0.12f)),
        "asker", floatArrayOf(0.69f, 0.16f, 0.985f, 0.78f),
    ),
    BATTLEFIELD(
        "bf", "Battlefield", 70, 93,
        "Oyun: Battlefield. Askerî savaş ve telsiz dili: kısa, net, emir kipinde. Rütbeleri ve askerî terimleri Türk Silahlı Kuvvetleri'ndeki karşılıklarıyla yaz. Sokak argosu yok ama askerlerin küfürlerini yumuşatma.",
        """Dagger
Murphy
Haynes
Mackay
Kimble
Irish
Recker
Pac
Pax Armata
NATO
Conquest
Breakthrough
Rush
Portal
Hazard Zone
Squad""", false,
        listOf(floatArrayOf(0f, 0f, 0.22f, 0.30f), floatArrayOf(0.74f, 0.82f, 1f, 1f)),
        "asker", floatArrayOf(0.69f, 0.16f, 0.985f, 0.78f),
    ),
    MORTAL_KOMBAT(
        "mk", "Mortal Kombat", 72, 96,
        "Oyun: Mortal Kombat (MK X ve MK11; Earthrealm, Outworld, Netherrealm). Dövüş ve meydan okuma dili: kısa, sert, iddialı; tanrılar ve imparatorlar ağırbaşlı konuşur. Sokak argosu yok ama küfürleri yumuşatma. Bitiriş ve hareket adlarını çevirme (Fatality, Brutality, Fatal Blow, Krushing Blow). 'Finish him/her' → 'Bitir onu', 'Get over here!' → 'Gel buraya!', 'Flawless Victory' → 'Kusursuz Zafer'.",
        """Scorpion
Sub-Zero
Raiden
Liu Kang
Kung Lao
Kitana
Jade
Mileena
Sonya Blade
Johnny Cage
Cassie Cage
Jax
Jacqui Briggs
Takeda
Kung Jin
Kotal Kahn
Shao Kahn
Shang Tsung
Quan Chi
Shinnok
Kronika
Geras
Cetrion
D'Vorah
Kano
Kabal
Erron Black
Ferra
Kollector
Frost
Noob Saibot
Skarlet
Baraka
Nightwolf
Fujin
Sindel
Sheeva
Reptile
Ermac
Goro
Tanya
Kenshi
Cyrax
Sektor
Earthrealm
Outworld
Netherrealm
Edenia
Shirai Ryu
Lin Kuei
Shaolin
Fatality
Fatal Blow
Krushing Blow
Flawless Block
X-Ray
Faction Kill
Krypt
Koins
Time Krystals
Finish Him = Bitir onu
Finish Her = Bitir onu
Get over here = Gel buraya
Flawless Victory = Kusursuz Zafer""", false,
        listOf(floatArrayOf(0f, 0f, 1f, 0.14f)), // can çubukları, adlar ve süre
        "dovus", floatArrayOf(0.69f, 0.16f, 0.985f, 0.78f),
    ),
    F1(
        "f1", "F1 25", 72, 96,
        "Oyun: EA SPORTS F1 25 (Formula 1; Braking Point hikâyesi, Konnersport takımı). Yarış mühendisinin telsiz dili: kısa, net, sakin. Sokak argosu yok. Türkçe F1 yayınlarındaki terimleri kullan: pit, pit stop, pit yolu, DRS, ERS, sıralama turları, güvenlik aracı, sanal güvenlik aracı, sarı/mavi/kırmızı bayrak, damalı bayrak, en hızlı tur, pole pozisyonu, lastik aşınması, yumuşak/orta/sert lastik, ara lastik, yağmur lastiği, kirli hava. 'Box, box' → 'Pite gir'. Pilot, takım ve pist adlarını çevirme.",
        """Formula 1
Grand Prix
DRS
ERS
Braking Point
Konnersport
Aiden Jackson
Devon Butler
Callie Mayer
Casper Akkerman
Red Bull Racing
Racing Bulls
Kick Sauber
Alpine
Aston Martin
Parc Fermé
pit
pit stop
pit lane = pit yolu
pit wall = pit duvarı
pit limiter = pit hız sınırlayıcısı
pit window = pit penceresi
safety car = güvenlik aracı
virtual safety car = sanal güvenlik aracı
pole position = pole pozisyonu
brake bias = fren dengesi
intermediates = ara lastikler
full wets = yağmur lastikleri
dirty air = kirli hava
undercut
overcut
slipstream""", false,
        listOf(floatArrayOf(0f, 0f, 0.24f, 0.62f), floatArrayOf(0.72f, 0.72f, 1f, 1f)), // sıralama kulesi, hız/vites göstergesi
        "yaris", floatArrayOf(0.69f, 0.16f, 0.985f, 0.78f),
    ),
    ACC(
        "acc", "Assetto Corsa Competizione", 72, 96,
        "Oyun: Assetto Corsa Competizione (GT3/GT4 yarış simülasyonu, GT World Challenge). Menü, araç ayarı ve yarış mesajları teknik; sokak argosu yok. Türk sim yarışçılarının kullandığı terimler: fren dengesi, çekiş kontrolü (TC), ABS, motor haritası, lastik basıncı, kamber, toe, viraj demiri, yerden yükseklik, amortisör, pit stop, zorunlu pit, pilot değişimi, ceza, pist sınırları, güvenlik puanı. Araç, takım ve pist adlarını çevirme.",
        """Assetto Corsa
GT3
GT4
GT World Challenge
Intercontinental GT Challenge
British GT
Spa-Francorchamps
Nürburgring
Hungaroring
Brands Hatch
Mount Panorama
Red Bull Ring
Laguna Seca
Watkins Glen
Paul Ricard
Hotlap
Hotstint
Superpole
pit
pit stop
pit lane = pit yolu
pit limiter = pit hız sınırlayıcısı
pit window = pit penceresi
safety car = güvenlik aracı
driver swap = pilot değişimi
brake bias = fren dengesi
traction control = çekiş kontrolü
tyre pressure = lastik basıncı
tyre pressures = lastik basınçları
ride height = yerden yükseklik
anti-roll bar = viraj demiri
bump stop = süspansiyon takozu
formation lap = ısınma turu
rolling start = hareketli start
track limits = pist sınırları
camber = kamber
toe""", false,
        emptyList(),
        "yaris", floatArrayOf(0.69f, 0.16f, 0.985f, 0.78f),
    ),
    AC_ODYSSEY(
        "aco", "Assassin's Creed Odyssey", 72, 96,
        "Oyun: Assassin's Creed Odyssey (MÖ 431, Peloponez Savaşı; paralı asker 'misthios' Kassandra ya da Alexios, gemi Adrestia, Kosmos Tarikatı). Antik Yunan havası: akıcı, yer yer esprili ve iğneleyici; tanrılara yemin ve kehanetler ağırbaşlı. Sokak argosu yok. 'Malaka' gibi Yunanca küfürleri doğal Türkçe karşılıkla ver (salak, lan); 'Chaire' → 'Selam', 'drachmae' → 'drahmi'. Tanrı ve şehir adlarını Türkçede bilinen hâliyle yaz (Athenai → Atina, Sparta, Zeus, Poseidon).",
        """Kassandra
Alexios
Deimos
Myrrine
Nikolaos
Phoibe
Barnabas
Herodotos
Sokrates
Perikles
Aspasia
Alkibiades
Brasidas
Kleon
Leonidas
Markos
Elpenor
Ikaros
Adrestia
Isu
Animus
Layla Hassan
Kephallonia
Megaris
Phokis
Attika
Lakonia
Argolis
Atlantis
Elysium
misthios
Eagle Bearer
Piece of Eden
Cult of Kosmos = Kosmos Tarikatı
Order of the Ancients = Kadimler Tarikatı
drachmae = drahmi
Athenai = Atina""", false,
        emptyList(),
        "", floatArrayOf(0.015f, 0.20f, 0.31f, 0.66f),
    ),
    AC_VALHALLA(
        "acv", "Assassin's Creed Valhalla", 72, 96,
        "Oyun: Assassin's Creed Valhalla (MS 9. yüzyıl; Viking Eivor ve Kuzgun Klanı İngiltere'de, yerleşim Ravensthorpe; Gizliler ve Kadimler Tarikatı). Viking destanı havası: sert, kısa, onurlu; şeref, yemin, kan bağı, tanrılar (Odin, Thor, Loki). Sokak argosu yok ama küfürleri yumuşatma. 'Skál' → 'Şerefe', 'Drengr' → 'yiğit'; 'Jarl', 'Skald' ve 'Völva' aynen. Sakson ve Danimarkalı kişi ve yer adlarını çevirme.",
        """Eivor
Sigurd
Randvi
Basim
Hytham
Dag
Styrbjorn
Ivarr
Ubba
Halfdan
Ceolbert
Soma
Guthrum
Alfred
Valka
Fulke
Rollo
Ravensthorpe
Fornburg
Norvegr
Englaland
Asgard
Jotunheim
Havi
Odin
Loki
Tyr
Freyja
Isu
Animus
Layla Hassan
Jomsvikings
Drengr
Jarl
Skald
Völva
Lunden
Jorvik
Wincestre
East Anglia
Mercia
Wessex
Northumbria
orlog
flyting
Hidden Ones = Gizliler
Order of the Ancients = Kadimler Tarikatı
Skál = Şerefe
Skål = Şerefe
Skal = Şerefe""", false,
        emptyList(),
        "", floatArrayOf(0.015f, 0.20f, 0.31f, 0.66f),
    ),
    FAR_CRY_6(
        "fc6", "Far Cry 6", 72, 96,
        "Oyun: Far Cry 6 (Karayipler'de hayali ada ülkesi Yara; diktatör Antón Castillo ve oğlu Diego'ya karşı gerilla grubu Libertad; kahraman Dani Rojas). Gerilla ve sokak dili: samimi, esprili, yerinde küfür. Araya giren İspanyolca sözleri doğal Türkçeyle ver (amigo → kanka, compañero → yoldaş, mierda → siktir). 'Resolver', 'Supremo' ve kişi/yer adlarını çevirme; '¡Viva Libertad!' → 'Yaşasın Libertad!'.",
        """Dani Rojas
Dani
Antón Castillo
Anton Castillo
Castillo
Diego
Clara García
Clara Garcia
Juan Cortez
Yara
Esperanza
Libertad
FND
Resolver
Supremo
Chicharrón
Chicharron
Guapo
Chorizo
Boom Boom
Oluso
Isla Santuario
Valle de Oro
Madrugada
El Este
Viviro
Máximas Matanzas
Los Bandidos
Viva Libertad = Yaşasın Libertad""", false,
        emptyList(),
        "sokak", floatArrayOf(0.015f, 0.20f, 0.31f, 0.66f),
    ),
    CRASH_4(
        "crash", "Crash Bandicoot 4", 72, 96,
        "Oyun: Crash Bandicoot 4: It's About Time (çizgi film tarzı platform oyunu; Crash, Coco, Aku Aku, Neo Cortex, Kuantum Maskeleri). Neşeli, esprili, çocuk dostu Türkçe; kötüler abartılı ve komik. Sokak argosu ve küfür yok. Karakter ve yer adlarını çevirme.",
        """Crash
Coco
Aku Aku
Uka Uka
Neo Cortex
Nina Cortex
Cortex
N. Tropy
N. Gin
Dingodile
Tawna
Lani-Loli
Ika-Ika
Kupuna-Wa
Akano
Wumpa
N. Sanity
N. Verted
Quantum Masks = Kuantum Maskeleri
Quantum Mask = Kuantum Maskesi""", false,
        emptyList(),
        "", floatArrayOf(0.015f, 0.20f, 0.31f, 0.66f),
    ),
    NTE(
        "nte", "Neverness to Everness", 72, 96,
        "Oyun: Neverness to Everness (NTE; anime tarzı açık dünya şehir RPG'si, Hethereau şehrinde doğaüstü anomaliler). Genç, samimi ve esprili konuşma; anime çevirilerindeki gibi doğal Türkçe. Sokak argosu yok. Karakter, mekân ve yetenek adlarını çevirme.",
        """Hethereau
Neverness to Everness
NTE""", false,
        emptyList(),
        "", floatArrayOf(0.69f, 0.16f, 0.985f, 0.78f),
    ),
    FALL_GUYS(
        "fallguys", "Fall Guys", 72, 96,
        "Oyun: Fall Guys (rengârenk parti ve eleme oyunu). Kısa, eğlenceli menü ve tur yazıları; sokak argosu yok. 'Qualified' → 'Elemeyi geçtin', 'Eliminated' → 'Elendin', 'Round' → 'Tur'. Tur adlarını ve 'Kudos', 'Show-Bucks', 'Crowns' gibi para/ödül adlarını çevirme.",
        """Fall Guys
Kudos
Show-Bucks
Crowns
Crown Shards
Fame Pass
Hex-A-Gone
Hex-A-Terrestrial
Fall Mountain
Jump Showdown
Royal Fumble
Door Dash
Slime Climb
Tip Toe
Fruit Chute
Block Party
See Saw
Gate Crash
Hoopsie Daisy
Tail Tag
Fall Ball
Jinxed
Roll Out
Knight Fever
Wall Guys
Big Fans
Thin Ice
Blast Ball
Blastlantis
Pegwin Pursuit
Lily Leapers
Qualified = Elemeyi geçtin
Eliminated = Elendin""", false,
        emptyList(),
        "", floatArrayOf(0.69f, 0.16f, 0.985f, 0.78f),
    ),
    OTHER(
        "other", "Diğer", 72, 96,
        "Oyun: bir video oyunu. Karakterin konuşma tarzına uygun, doğal ve akıcı Türkçe.",
        "", false,
        emptyList(),
        "", floatArrayOf(0.69f, 0.16f, 0.985f, 0.78f),
    );

    companion object {
        fun of(id: String?): GameProfile = entries.firstOrNull { it.id == id } ?: GTA6
        val current: GameProfile get() = of(Prefs.game)
    }
}
