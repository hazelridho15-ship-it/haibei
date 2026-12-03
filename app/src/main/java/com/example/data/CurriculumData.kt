package com.example.data

object CurriculumData {

    val modules: List<LearningModule> = listOf(
        LearningModule(
            id = 1,
            badge = "Modul 1",
            title = "Fondasi Pinyin & 4 Nada Dasar",
            subtitle = "Kunci melafalkan Mandarin bisnis agar tidak salah arti di depan klien",
            durationMinutes = 7,
            overviewNote = "Dalam Bahasa Mandarin, satu suku kata yang sama bisa memiliki 4 arti berbeda tergantung tinggi-rendah nada (shēngdiào). Pemula bisnis cukup fokus menguasai 4 nada inti + Pinyin agar langsung percaya diri berbicara.",
            keyConceptTitle = "Peta Cepat 4 Nada Bisnis",
            keyConcepts = listOf(
                "Nada 1 (ā — Datar & Tinggi): Suara rata dan stabil seperti nada 'sol'. Contoh: gōngsī (公司 = perusahaan).",
                "Nada 2 (á — Naik): Seperti nada bertanya 'Hah?'. Contoh: máng (忙 = sibuk).",
                "Nada 3 (ǎ — Turun lalu Naik): Rendah di tenggorokan lalu naik lembut. Contoh: hǎo (好 = baik).",
                "Nada 4 (à — Turun Tegas): Singkat dan tegas seperti perintah. Contoh: mài (卖 = menjual)."
            ),
            phrases = listOf(
                MandarinPhrase(
                    id = "m1_p1",
                    hanzi = "公司",
                    pinyin = "gōngsī",
                    meaningId = "Perusahaan",
                    usageTip = "Kedua suku kata memakai Nada 1 (datar-tinggi). Sering dipakai saat memperkenalkan tempat kerja.",
                    toneHint = "Nada 1 + Nada 1"
                ),
                MandarinPhrase(
                    id = "m1_p2",
                    hanzi = "工作",
                    pinyin = "gōngzuò",
                    meaningId = "Pekerjaan / Bekerja",
                    usageTip = "Nada 1 datar diikuti Nada 4 turun tegas. Contoh: Wǒ zài Yìnní gōngzuò (Saya bekerja di Indonesia).",
                    toneHint = "Nada 1 + Nada 4"
                ),
                MandarinPhrase(
                    id = "m1_p3",
                    hanzi = "客户",
                    pinyin = "kèhù",
                    meaningId = "Klien / Pelanggan",
                    usageTip = "Dua Nada 4 berturut-turut, ucapkan singkat dan tegas.",
                    toneHint = "Nada 4 + Nada 4"
                ),
                MandarinPhrase(
                    id = "m1_p4",
                    hanzi = "老板",
                    pinyin = "lǎobǎn",
                    meaningId = "Bos / Pemilik Perusahaan",
                    usageTip = "Aturan unik: dua Nada 3 bertemu (lǎo + bǎn), suku kata pertama dibaca seperti Nada 2 -> láobǎn!",
                    toneHint = "Nada 3 + Nada 3 (dibaca 2+3)"
                ),
                MandarinPhrase(
                    id = "m1_p5",
                    hanzi = "合作",
                    pinyin = "hézuò",
                    meaningId = "Kerja sama / Kolaborasi",
                    usageTip = "Kata favorit dunia bisnis Tiongkok: Hézuò yúkuài! (Semoga kerja sama kita menyenangkan!).",
                    toneHint = "Nada 2 + Nada 4"
                ),
                MandarinPhrase(
                    id = "m1_p6",
                    hanzi = "买 / 卖",
                    pinyin = "mǎi / mài",
                    meaningId = "Membeli (Nada 3) / Menjual (Nada 4)",
                    usageTip = "Bukti pentingnya nada di bisnis: salah nada bisa terbalik antara beli dan jual!",
                    toneHint = "Nada 3 vs Nada 4"
                )
            ),
            toneDrills = listOf(
                ToneDrillItem(
                    id = "td_1",
                    hanzi = "高",
                    syllableBase = "gao",
                    pinyinWithTone = "gāo",
                    correctTone = 1,
                    meaningId = "Tinggi (misal: kualitas tinggi / harga tinggi)",
                    businessExample = "Zhìliàng hěn gāo (Kualitasnya sangat tinggi)"
                ),
                ToneDrillItem(
                    id = "td_2",
                    hanzi = "忙",
                    syllableBase = "mang",
                    pinyinWithTone = "máng",
                    correctTone = 2,
                    meaningId = "Sibuk",
                    businessExample = "Zuìjìn gōngzuò hěn máng (Akhir-akhir ini kerja sangat sibuk)"
                ),
                ToneDrillItem(
                    id = "td_3",
                    hanzi = "买",
                    syllableBase = "mai",
                    pinyinWithTone = "mǎi",
                    correctTone = 3,
                    meaningId = "Membeli",
                    businessExample = "Wǒmen xiǎng mǎi zhège chǎnpǐn (Kami ingin membeli produk ini)"
                ),
                ToneDrillItem(
                    id = "td_4",
                    hanzi = "卖",
                    syllableBase = "mai",
                    pinyinWithTone = "mài",
                    correctTone = 4,
                    meaningId = "Menjual",
                    businessExample = "Zhège chǎnpǐn mài de hěn hǎo (Produk ini terjual sangat baik)"
                )
            ),
            starterQuiz = listOf(
                QuizQuestion(
                    id = "m1_q1",
                    question = "Apa arti dari kata bisnis di bawah ini?",
                    hanziPrompt = "公司",
                    pinyinPrompt = "gōngsī",
                    options = listOf("Perusahaan", "Rapat", "Kontrak", "Jadwal"),
                    correctIndex = 0,
                    explanation = "公司 (gōngsī) berarti 'perusahaan' dan menggunakan kombinasi Nada 1 + Nada 1."
                ),
                QuizQuestion(
                    id = "m1_q2",
                    question = "Nada manakah yang dilafalkan turun secara singkat dan tegas?",
                    options = listOf("Nada 1 (ā)", "Nada 2 (á)", "Nada 3 (ǎ)", "Nada 4 (à)"),
                    correctIndex = 3,
                    explanation = "Nada 4 (à) adalah nada turun tegas, seperti pada kata 卖 (mài = menjual)."
                ),
                QuizQuestion(
                    id = "m1_q3",
                    question = "Jika Anda ingin mengatakan 'Membeli', Pinyin mana yang benar?",
                    options = listOf("māi", "mái", "mǎi", "mài"),
                    correctIndex = 2,
                    explanation = "买 (mǎi, Nada 3) berarti membeli, sedangkan 卖 (mài, Nada 4) berarti menjual."
                ),
                QuizQuestion(
                    id = "m1_q4",
                    question = "Bagaimana cara membaca 老板 (lǎobǎn) secara natural?",
                    hanziPrompt = "老板",
                    pinyinPrompt = "lǎobǎn",
                    options = listOf(
                        "Suku kata pertama berubah menjadi Nada 2 (láobǎn)",
                        "Keduanya dibaca datar tinggi (lāobān)",
                        "Suku kata kedua dibaca Nada 4 (lǎobàn)",
                        "Keduanya dibaca sangat pelan tanpa nada"
                    ),
                    correctIndex = 0,
                    explanation = "Saat dua Nada 3 bertemu (tone sandhi), nada pertama otomatis naik menjadi Nada 2 agar lebih mudah diucapkan."
                ),
                QuizQuestion(
                    id = "m1_q5",
                    question = "Apa makna kata 合作 (hézuò) dalam konteks profesional?",
                    hanziPrompt = "合作",
                    pinyinPrompt = "hézuò",
                    options = listOf("Lembur", "Kerja sama", "Cuti kantor", "Kirim email"),
                    correctIndex = 1,
                    explanation = "合作 (hézuò) berarti kerja sama/kolaborasi—salah satu kata paling sering dipakai saat meeting dengan mitra Tiongkok."
                )
            ),
            suggestedLaoshiQuestions = listOf(
                "Bagaimana trik cepat membedakan Nada 2 dan Nada 3?",
                "Buatkan 3 contoh kata Pinyin yang sering dipakai di bidang kerja saya",
                "Kenapa pelafalan lǎobǎn berubah jadi láobǎn?"
            )
        ),
        LearningModule(
            id = 2,
            badge = "Modul 2",
            title = "Etika & Sapaan Profesional",
            subtitle = "Sapaan sopan Nín hǎo, perkenalan jabatan, dan etika tukar kartu nama",
            durationMinutes = 8,
            overviewNote = "Kesan pertama sangat menentukan dalam budaya bisnis Tiongkok. Gunakan 'Nín' (Anda hormat) kepada atasan atau klien, sebutkan marga + jabatan (misal: Wáng Jīnglǐ), dan selalu serahkan kartu nama dengan dua tangan.",
            keyConceptTitle = "3 Aturan Emas Perkenalan Bisnis",
            keyConcepts = listOf(
                "Gunakan 您好 (Nín hǎo) untuk klien, senior, atau orang yang baru dikenal; 你好 (Nǐ hǎo) untuk rekan sebaya.",
                "Format sapaan jabatan di Tiongkok: [Marga] + [Jabatan]. Contoh: 王经理 (Wáng Jīnglǐ = Manajer Wang), bukan Jīnglǐ Wáng.",
                "Saat menukar kartu nama 名片 (míngpiàn), pegang dengan dua tangan, baca sejenak dengan hormat, lalu letakkan di meja—jangan langsung dimasukkan ke saku celana."
            ),
            phrases = listOf(
                MandarinPhrase(
                    id = "m2_p1",
                    hanzi = "您好，很高兴认识您。",
                    pinyin = "Nín hǎo, hěn gāoxìng rènshi nín.",
                    meaningId = "Halo (hormat), sangat senang berkenalan dengan Anda.",
                    usageTip = "Kalimat pembuka paling aman dan profesional saat pertama kali bertemu klien atau atasan."
                ),
                MandarinPhrase(
                    id = "m2_p2",
                    hanzi = "我叫……，负责……部门。",
                    pinyin = "Wǒ jiào..., fùzé... bùmén.",
                    meaningId = "Nama saya..., saya bertanggung jawab di departemen...",
                    usageTip = "Langsung menjelaskan nama dan peran Anda secara ringkas dalam 5 detik."
                ),
                MandarinPhrase(
                    id = "m2_p3",
                    hanzi = "这是我的名片，请多多关照。",
                    pinyin = "Zhè shì wǒ de míngpiàn, qǐng duōduō guānzhào.",
                    meaningId = "Ini kartu nama saya, mohon kerja sama dan bimbingannya.",
                    usageTip = "Ucapkan sambil menyerahkan kartu nama menggunakan kedua tangan dengan tulisan menghadap lawan bicara."
                ),
                MandarinPhrase(
                    id = "m2_p4",
                    hanzi = "王经理 / 李总",
                    pinyin = "Wáng Jīnglǐ / Lǐ Zǒng",
                    meaningId = "Manajer Wang / Direktur (CEO) Li",
                    usageTip = "Tambahkan 总 (Zǒng) setelah marga untuk menyapa direktur, GM, atau pemilik perusahaan."
                ),
                MandarinPhrase(
                    id = "m2_p5",
                    hanzi = "请问您贵姓？",
                    pinyin = "Qǐngwèn nín guìxìng?",
                    meaningId = "Permisi, boleh saya tahu marga Anda?",
                    usageTip = "Bentuk sangat sopan untuk menanyakan nama/marga lawan bicara yang baru dikenal."
                ),
                MandarinPhrase(
                    id = "m2_p6",
                    hanzi = "幸会，幸会！",
                    pinyin = "Xìnghuì, xìnghuì!",
                    meaningId = "Suatu kehormatan bertemu Anda!",
                    usageTip = "Ungkapan elegan yang memberi kesan Anda memahami etika bisnis tingkat tinggi."
                )
            ),
            starterQuiz = listOf(
                QuizQuestion(
                    id = "m2_q1",
                    question = "Sapaan mana yang paling sopan untuk menyapa klien baru atau direktur?",
                    options = listOf("你好 (Nǐ hǎo)", "您好 (Nín hǎo)", "再见 (Zàijiàn)", "没事 (Méishì)"),
                    correctIndex = 1,
                    explanation = "您好 (Nín hǎo) memakai kata ganti hormat 您 (nín) yang tepat untuk klien dan atasan."
                ),
                QuizQuestion(
                    id = "m2_q2",
                    question = "Bagaimana cara menyapa 'Manajer Chen' (Marga: 陈 Chén) yang benar?",
                    options = listOf("经理陈 (Jīnglǐ Chén)", "陈经理 (Chén Jīnglǐ)", "陈你好 (Chén Nǐ hǎo)", "我陈经理 (Wǒ Chén Jīnglǐ)"),
                    correctIndex = 1,
                    explanation = "Dalam Bahasa Mandarin, marga selalu diletakkan di depan jabatan: 陈经理 (Chén Jīnglǐ)."
                ),
                QuizQuestion(
                    id = "m2_q3",
                    question = "Apa arti dari 名片 (míngpiàn)?",
                    hanziPrompt = "名片",
                    pinyinPrompt = "míngpiàn",
                    options = listOf("Surat kontrak", "Kartu nama", "Ruang rapat", "Email perusahaan"),
                    correctIndex = 1,
                    explanation = "名片 (míngpiàn) artinya kartu nama. Selalu serahkan dan terima dengan kedua tangan."
                ),
                QuizQuestion(
                    id = "m2_q4",
                    question = "Kapan ungkapan 请多多关照 (Qǐng duōduō guānzhào) paling tepat digunakan?",
                    hanziPrompt = "请多多关照",
                    pinyinPrompt = "Qǐng duōduō guānzhào",
                    options = listOf(
                        "Saat mengakhiri perkenalan diri dengan klien/tim baru",
                        "Saat menolak tawaran harga",
                        "Saat meminta izin sakit",
                        "Saat menanyakan jam rapat"
                    ),
                    correctIndex = 0,
                    explanation = "请多多关照 berarti 'mohon kerja sama dan arahannya'—penutup perkenalan yang sangat sopan."
                ),
                QuizQuestion(
                    id = "m2_q5",
                    question = "Jika Anda menyapa pemilik perusahaan bermarga Lín (林), panggilan paling hormat adalah...",
                    options = listOf("林总 (Lín Zǒng)", "总林 (Zǒng Lín)", "林客户 (Lín Kèhù)", "林公司 (Lín Gōngsī)"),
                    correctIndex = 0,
                    explanation = "总 (Zǒng) merupakan singkatan dari 总经理 (General Manager/Direktur) dan ditempatkan setelah marga."
                )
            ),
            suggestedLaoshiQuestions = listOf(
                "Kapan pakai Nín dan kapan pakai Nǐ di kantor?",
                "Buatkan skrip perkenalan diri singkat untuk bidang kerja saya",
                "Bagaimana cara sopan memanggil rekan kerja Tiongkok yang belum punya jabatan?"
            )
        ),
        LearningModule(
            id = 3,
            badge = "Modul 3",
            title = "Angka, Waktu & Jadwal Meeting",
            subtitle = "Menguasai angka, hari kerja, jam, dan mengatur rapat (kāihuì) tanpa bingung",
            durationMinutes = 9,
            overviewNote = "Sistem hari dan jam di Mandarin sangat logis! Hari Senin hingga Sabtu cukup menambahkan angka 1–6 setelah 星期 (Xīngqī). Format waktu selalu urut dari besar ke kecil: Tanggal → Hari → Pagi/Siang → Jam.",
            keyConceptTitle = "Rumus Cepat Hari & Jam Meeting",
            keyConcepts = listOf(
                "Hari Kerja: 星期一 (Senin), 星期二 (Selasa), 星期三 (Rabu), 星期四 (Kamis), 星期五 (Jumat).",
                "Format Jam: [Angka] + 点 (diǎn) + [Menit] + 分 (fēn). Setengah jam pakai 半 (bàn). Contoh: 2:30 = 两点半 (liǎng diǎn bàn).",
                "Perhatian khusus angka 2 untuk jam: gunakan 两 (liǎng), BUKAN 二 (èr). Jadi jam 2 adalah 两点 (liǎng diǎn)."
            ),
            phrases = listOf(
                MandarinPhrase(
                    id = "m3_p1",
                    hanzi = "我们什么时候开会？",
                    pinyin = "Wǒmen shénme shíhou kāihuì?",
                    meaningId = "Kapan kita akan rapat?",
                    usageTip = "开会 (kāihuì) = mengadakan/mengikuti rapat. Kalimat inti untuk koordinasi kalender."
                ),
                MandarinPhrase(
                    id = "m3_p2",
                    hanzi = "明天上午十点方便吗？",
                    pinyin = "Míngtiān shàngwǔ shí diǎn fāngbiàn ma?",
                    meaningId = "Apakah besok pagi jam 10 Anda senggang/nyaman?",
                    usageTip = "方便吗 (fāngbiàn ma = apakah nyaman/bisa?) jauh lebih sopan daripada langsung menuntut jadwal."
                ),
                MandarinPhrase(
                    id = "m3_p3",
                    hanzi = "星期三下午两点半。",
                    pinyin = "Xīngqīsān xiàwǔ liǎng diǎn bàn.",
                    meaningId = "Hari Rabu sore jam 2.30.",
                    usageTip = "Ingat urutan besar → kecil: Hari (Xīngqīsān) → Sore (xiàwǔ) → Jam (liǎng diǎn bàn)."
                ),
                MandarinPhrase(
                    id = "m3_p4",
                    hanzi = "没问题，我们准时开始。",
                    pinyin = "Méi wèntí, wǒmen zhǔnshí kāishǐ.",
                    meaningId = "Tidak masalah, kita mulai tepat waktu.",
                    usageTip = "准时 (zhǔnshí = tepat waktu) sangat dihargai dalam budaya profesional."
                ),
                MandarinPhrase(
                    id = "m3_p5",
                    hanzi = "不好意思，会议可以改期吗？",
                    pinyin = "Bù hǎoyìsi, huìyì kěyǐ gǎiqī ma?",
                    meaningId = "Maaf, apakah rapatnya bisa dijadwalkan ulang?",
                    usageTip = "Awali dengan 不好意思 (bù hǎoyìsi = maaf/sungkan) agar permintaan reschedule terdengar ramah."
                ),
                MandarinPhrase(
                    id = "m3_p6",
                    hanzi = "大概需要三十分钟。",
                    pinyin = "Dàgài xūyào sānshí fēnzhōng.",
                    meaningId = "Kira-kira membutuhkan waktu 30 menit.",
                    usageTip = "Berguna untuk memberi estimasi durasi rapat ke atasan atau klien sibuk."
                )
            ),
            starterQuiz = listOf(
                QuizQuestion(
                    id = "m3_q1",
                    question = "Apa arti dari 星期四 (Xīngqīsì)?",
                    hanziPrompt = "星期四",
                    pinyinPrompt = "Xīngqīsì",
                    options = listOf("Hari Selasa", "Hari Rabu", "Hari Kamis", "Hari Jumat"),
                    correctIndex = 2,
                    explanation = "四 (sì) berarti 4, sehingga 星期四 adalah hari kerja ke-4 yaitu Kamis."
                ),
                QuizQuestion(
                    id = "m3_q2",
                    question = "Bagaimana penyebutan 'Jam 2.30' yang tepat dalam Bahasa Mandarin?",
                    options = listOf("二点半 (èr diǎn bàn)", "两点半 (liǎng diǎn bàn)", "半两点 (bàn liǎng diǎn)", "两分半 (liǎng fēn bàn)"),
                    correctIndex = 1,
                    explanation = "Untuk menyatakan jam 2, selalu pakai 两 (liǎng), sehingga menjadi 两点半 (liǎng diǎn bàn)."
                ),
                QuizQuestion(
                    id = "m3_q3",
                    question = "Kata kerja apa yang berarti 'rapat / meeting'?",
                    options = listOf("名片 (míngpiàn)", "合作 (hézuò)", "开会 (kāihuì)", "改期 (gǎiqī)"),
                    correctIndex = 2,
                    explanation = "开会 (kāihuì) secara harfiah berarti 'membuka rapat' dan digunakan untuk rapat tatap muka maupun online."
                ),
                QuizQuestion(
                    id = "m3_q4",
                    question = "Kalimat 'Míngtiān shàngwǔ shí diǎn fāngbiàn ma?' menanyakan tentang...",
                    hanziPrompt = "明天上午十点方便吗？",
                    pinyinPrompt = "Míngtiān shàngwǔ shí diǎn fāngbiàn ma?",
                    options = listOf(
                        "Apakah besok pagi jam 10 tersedia",
                        "Apakah kemarin sore jam 10 ada rapat",
                        "Berapa harga produk hari ini",
                        "Di mana lokasi ruang rapat"
                    ),
                    correctIndex = 0,
                    explanation = "明天 (besok) + 上午 (pagi) + 十点 (jam 10) + 方便吗 (apakah nyaman/bisa?)."
                ),
                QuizQuestion(
                    id = "m3_q5",
                    question = "Jika ingin menjadwalkan ulang rapat secara sopan, frasa kuncinya adalah...",
                    options = listOf("改期 (gǎiqī)", "准时 (zhǔnshí)", "幸会 (xìnghuì)", "公司 (gōngsī)"),
                    correctIndex = 0,
                    explanation = "改期 (gǎiqī) berarti mengubah tanggal/jadwal (reschedule)."
                )
            ),
            suggestedLaoshiQuestions = listOf(
                "Bagaimana cara menyebut angka jutaan/ribuan saat bahas budget?",
                "Buatkan kalimat mengatur meeting online Zoom untuk bidang kerja saya",
                "Apa bedanya 上午 (shàngwǔ) dan 早上 (zǎoshang)?"
            )
        ),
        LearningModule(
            id = 4,
            badge = "Modul 4",
            title = "Komunikasi Kantor & Chat WeChat/Email",
            subtitle = "Frasa kilat konfirmasi dokumen, minta bantuan sopan, dan etika chat kerja",
            durationMinutes = 8,
            overviewNote = "Rekan kerja Tiongkok sangat responsif di WeChat/DingTalk/Email. Membalas cepat dengan '收到，谢谢' (Shōudào, xièxie = Diterima, terima kasih) adalah standar profesional wajib agar pengirim tahu pesan Anda sudah terbaca.",
            keyConceptTitle = "Etika Chat Kantor Ala Profesional Tiongkok",
            keyConcepts = listOf(
                "Selalu balas 收到 (Shōudào = Diterima/Noted) saat menerima instruksi atau file di grup kerja.",
                "Gunakan 麻烦您 (Máfan nín = Mohon bantuannya / Maaf merepotkan) sebelum meminta tolong.",
                "Saat pamit pulang atau berterima kasih atas kerja keras rekan, ucapkan 辛苦了 (Xīnkǔ le = Terima kasih atas kerja kerasnya)!"
            ),
            phrases = listOf(
                MandarinPhrase(
                    id = "m4_p1",
                    hanzi = "收到，谢谢！",
                    pinyin = "Shōudào, xièxie!",
                    meaningId = "Diterima / Noted, terima kasih!",
                    usageTip = "Balasan WeChat kerja nomor 1 paling sering dipakai untuk konfirmasi tugas atau file."
                ),
                MandarinPhrase(
                    id = "m4_p2",
                    hanzi = "文件已经发到您邮箱了，请查收。",
                    pinyin = "Wénjiàn yǐjīng fā dào nín yóuxiāng le, qǐng cháshōu.",
                    meaningId = "Dokumennya sudah dikirim ke email Anda, mohon dicek.",
                    usageTip = "请查收 (qǐng cháshōu = please find attached/check) adalah frasa standar penutup email bisnis."
                ),
                MandarinPhrase(
                    id = "m4_p3",
                    hanzi = "麻烦您帮忙确认一下。",
                    pinyin = "Máfan nín bāngmáng quèrèn yíxià.",
                    meaningId = "Mohon bantuannya untuk konfirmasi sebentar.",
                    usageTip = "Penambahan 一下 (yíxià = sebentar) membuat permintaan terasa ringan dan sangat sopan."
                ),
                MandarinPhrase(
                    id = "m4_p4",
                    hanzi = "好的，我马上处理。",
                    pinyin = "Hǎo de, wǒ mǎshàng chǔlǐ.",
                    meaningId = "Baik, saya akan segera proses.",
                    usageTip = "马上 (mǎshàng = segera) menunjukkan sikap kerja proaktif dan sigap."
                ),
                MandarinPhrase(
                    id = "m4_p5",
                    hanzi = "不好意思，让您久等了。",
                    pinyin = "Bù hǎoyìsi, ràng nín jiǔděng le.",
                    meaningId = "Maaf sudah membuat Anda menunggu lama.",
                    usageTip = "Sangat efektif jika Anda telat membalas chat atau sedikit terlambat masuk rapat."
                ),
                MandarinPhrase(
                    id = "m4_p6",
                    hanzi = "大家辛苦了，我先下班了！",
                    pinyin = "Dàjiā xīnkǔ le, wǒ xiān xiàbān le!",
                    meaningId = "Terima kasih kerja kerasnya semuanya, saya izin pulang duluan!",
                    usageTip = "Etika pamit pulang kantor yang hangat dan disukai rekan kerja."
                )
            ),
            starterQuiz = listOf(
                QuizQuestion(
                    id = "m4_q1",
                    question = "Balasan singkat paling profesional di WeChat saat menerima file dari atasan adalah...",
                    options = listOf("收到，谢谢 (Shōudào, xièxie)", "下班了 (Xiàbān le)", "幸会 (Xìnghuì)", "名片 (Míngpiàn)"),
                    correctIndex = 0,
                    explanation = "收到 (Shōudào) artinya 'diterima/noted' dan menjadi etiket wajib di chat kerja Tiongkok."
                ),
                QuizQuestion(
                    id = "m4_q2",
                    question = "Apa arti frasa penutup email 请查收 (qǐng cháshōu)?",
                    hanziPrompt = "请查收",
                    pinyinPrompt = "qǐng cháshōu",
                    options = listOf("Mohon tunggu sebentar", "Mohon dicek dan diterima", "Mohon dijadwalkan ulang", "Mohon datang ke kantor"),
                    correctIndex = 1,
                    explanation = "请查收 dipakai setelah mengirim lampiran atau dokumen agar penerima memeriksanya."
                ),
                QuizQuestion(
                    id = "m4_q3",
                    question = "Bagaimana cara paling sopan mengawali permintaan tolong kepada senior?",
                    options = listOf("麻烦您 (Máfan nín)", "马上 (Mǎshàng)", "客户 (Kèhù)", "星期五 (Xīngqīwǔ)"),
                    correctIndex = 0,
                    explanation = "麻烦您 (Máfan nín) secara sopan berarti 'maaf merepotkan Anda / mohon bantuannya'."
                ),
                QuizQuestion(
                    id = "m4_q4",
                    question = "Ungkapan 辛苦了 (Xīnkǔ le) di dunia kerja berarti...",
                    hanziPrompt = "辛苦了",
                    pinyinPrompt = "Xīnkǔ le",
                    options = listOf(
                        "Anda salah kirim file",
                        "Terima kasih atas kerja keras Anda",
                        "Rapat dibatalkan",
                        "Saya sedang cuti"
                    ),
                    correctIndex = 1,
                    explanation = "辛苦了 adalah bentuk apresiasi hangat atas usaha/kerja keras rekan atau tim."
                ),
                QuizQuestion(
                    id = "m4_q5",
                    question = "Jika Anda baru bisa membalas pesan klien setelah lama, kalimat yang tepat adalah...",
                    options = listOf(
                        "不好意思，让您久等了 (Bù hǎoyìsi, ràng nín jiǔděng le)",
                        "我们什么时候开会 (Wǒmen shénme shíhou kāihuì)",
                        "这是我的名片 (Zhè shì wǒ de míngpiàn)",
                        "大概需要三十分钟 (Dàgài xūyào sānshí fēnzhōng)"
                    ),
                    correctIndex = 0,
                    explanation = "让您久等了 artinya 'membuat Anda menunggu lama', didahului 不好意思 untuk meminta maaf dengan tulus."
                )
            ),
            suggestedLaoshiQuestions = listOf(
                "Buatkan template email follow-up singkat untuk bidang kerja saya",
                "Bagaimana cara sopan bilang 'saya belum selesai, butuh waktu tambahan'?",
                "Apakah boleh pakai emoji di WeChat dengan atasan Tiongkok?"
            )
        ),
        LearningModule(
            id = 5,
            badge = "Modul 5",
            title = "Basa-Basi Bisnis & Jamuan Makan",
            subtitle = "Small talk aman dengan klien Tiongkok & etika makan untuk membangun relasi (guānxì)",
            durationMinutes = 8,
            overviewNote = "Dalam bisnis Tiongkok, kepercayaan sering dibangun di meja makan (guānxì). Topik basa-basi paling aman adalah perjalanan, makanan lokal, dan cuaca. Hindari topik sensitif, dan saat bersulang dengan senior, posisikan gelas Anda sedikit lebih rendah!",
            keyConceptTitle = "Panduan Relasi & Meja Makan Bisnis",
            keyConcepts = listOf(
                "Topik Small Talk Aman: penerbangan/perjalanan (lùshang), cuaca (tiānqì), dan kuliner lokal (měishí).",
                "Etika Bersulang: Jika tidak minum alkohol, katakan 随意 (suíyì = sebisanya/santai) atau gunakan teh—tetap sopan!",
                "Saat bersulang dengan atasan/klien, sentuhkan bibir gelas Anda lebih rendah daripada gelas mereka sebagai tanda hormat."
            ),
            phrases = listOf(
                MandarinPhrase(
                    id = "m5_p1",
                    hanzi = "欢迎来到印尼！路上辛苦了。",
                    pinyin = "Huānyíng lái dào Yìnní! Lùshang xīnkǔ le.",
                    meaningId = "Selamat datang di Indonesia! Pasti lelah di perjalanan.",
                    usageTip = "Kalimat sambutan yang langsung mencairkan suasana saat klien tiba dari Tiongkok."
                ),
                MandarinPhrase(
                    id = "m5_p2",
                    hanzi = "您是第一次来雅加达吗？",
                    pinyin = "Nín shì dì-yī cì lái Yǎjiādá ma?",
                    meaningId = "Apakah ini pertama kalinya Anda datang ke Jakarta?",
                    usageTip = "Pembuka obrolan ringan yang ramah saat berjalan menuju ruang rapat atau restoran."
                ),
                MandarinPhrase(
                    id = "m5_p3",
                    hanzi = "请慢用，多吃一点！",
                    pinyin = "Qǐng mànyòng, duō chī yìdiǎn!",
                    meaningId = "Selamat menikmati, silakan makan yang banyak!",
                    usageTip = "Menunjukkan keramahan tuan rumah saat jamuan makan bisnis."
                ),
                MandarinPhrase(
                    id = "m5_p4",
                    hanzi = "这道菜真好吃！",
                    pinyin = "Zhè dào cài zhēn hǎochī!",
                    meaningId = "Hidangan ini enak sekali!",
                    usageTip = "Memuji makanan yang dipilih tuan rumah adalah cara paling natural untuk menyenangkan klien."
                ),
                MandarinPhrase(
                    id = "m5_p5",
                    hanzi = "祝我们合作愉快，干杯！",
                    pinyin = "Zhù wǒmen hézuò yúkuài, gānbēi!",
                    meaningId = "Semoga kerja sama kita sukses dan menyenangkan, bersulang!",
                    usageTip = "Kalimat toast bisnis klasik. Boleh diganti teh/air mineral sambil tetap merendahkan gelas."
                ),
                MandarinPhrase(
                    id = "m5_p6",
                    hanzi = "谢谢您的盛情款待！",
                    pinyin = "Xièxie nín de shèngqíng kuǎndài!",
                    meaningId = "Terima kasih banyak atas jamuan hangat Anda!",
                    usageTip = "Ucapkan setelah selesai makan malam bersama klien atau saat mengirim pesan terima kasih."
                )
            ),
            starterQuiz = listOf(
                QuizQuestion(
                    id = "m5_q1",
                    question = "Apa arti sambutan 'Lùshang xīnkǔ le' saat menjemput tamu bisnis?",
                    hanziPrompt = "路上辛苦了",
                    pinyinPrompt = "Lùshang xīnkǔ le",
                    options = listOf(
                        "Pasti lelah di perjalanan (terima kasih sudah datang jauh-jauh)",
                        "Jalanan sangat sepi hari ini",
                        "Rapatnya dimulai di lobi",
                        "Makanan sudah siap di meja"
                    ),
                    correctIndex = 0,
                    explanation = "路上 (di jalan) + 辛苦了 (lelah/kerja keras) adalah bentuk empati hangat kepada tamu yang baru tiba."
                ),
                QuizQuestion(
                    id = "m5_q2",
                    question = "Bagaimana posisi gelas yang sopan saat bersulang dengan klien senior?",
                    options = listOf(
                        "Lebih tinggi dari gelas klien",
                        "Sedikit lebih rendah dari gelas klien",
                        "Tidak perlu mengangkat gelas",
                        "Menyilangkan tangan saat bersulang"
                    ),
                    correctIndex = 1,
                    explanation = "Merendahkan bibir gelas lebih rendah dari senior/klien merupakan simbol penghormatan dalam budaya Tiongkok."
                ),
                QuizQuestion(
                    id = "m5_q3",
                    question = "Frasa 'Zhù wǒmen hézuò yúkuài' digunakan untuk mendoakan...",
                    hanziPrompt = "祝我们合作愉快",
                    pinyinPrompt = "Zhù wǒmen hézuò yúkuài",
                    options = listOf(
                        "Semoga perjalanan pulang aman",
                        "Semoga kerja sama kita menyenangkan/sukses",
                        "Semoga makanan terasa pedas",
                        "Semoga proyek cepat selesai hari ini"
                    ),
                    correctIndex = 1,
                    explanation = "祝 (semoga) + 我们 (kita) + 合作愉快 (kerja sama menyenangkan) adalah ungkapan toast bisnis paling populer."
                ),
                QuizQuestion(
                    id = "m5_q4",
                    question = "Jika Anda tidak minum alkohol saat jamuan bisnis, kata sopan untuk bersulang santai adalah...",
                    options = listOf("随意 (suíyì)", "改期 (gǎiqī)", "查收 (cháshōu)", "下班 (xiàbān)"),
                    correctIndex = 0,
                    explanation = "随意 (suíyì) berarti 'sebisanya/santai saja', dan bersulang dengan teh juga sangat dihormati."
                ),
                QuizQuestion(
                    id = "m5_q5",
                    question = "Untuk memuji masakan yang dipesan tuan rumah, Anda bisa mengucapkan...",
                    options = listOf(
                        "这道菜真好吃 (Zhè dào cài zhēn hǎochī)",
                        "这是我的名片 (Zhè shì wǒ de míngpiàn)",
                        "明天见 (Míngtiān jiàn)",
                        "我马上处理 (Wǒ mǎshàng chǔlǐ)"
                    ),
                    correctIndex = 0,
                    explanation = "这道菜真好吃 berarti 'hidangan ini sangat enak' dan selalu membawa suasana positif di meja makan."
                )
            ),
            suggestedLaoshiQuestions = listOf(
                "Bagaimana cara menolak alkohol dengan sopan saat makan malam dengan klien?",
                "Buatkan topik basa-basi bisnis yang cocok untuk bidang kerja saya",
                "Apa arti konsep guānxì (关系) dalam kerja sama bisnis Tiongkok?"
            )
        )
    )

    val builtInScenarios: List<RoleplayScenario> = listOf(
        RoleplayScenario(
            id = "scenario_new_client",
            title = "Perkenalan Klien Baru",
            partnerName = "Chen Zǒng (陈总)",
            partnerRole = "Direktur Kemitraan dari Shanghai",
            description = "Anda baru pertama kali bertemu klien potensial dari Tiongkok sebelum presentasi bisnis.",
            goal = "Sapa dengan sopan (Nín hǎo), perkenalkan nama & peran Anda, serta tukar kartu nama.",
            difficultyLabel = "Pemula"
        ),
        RoleplayScenario(
            id = "scenario_schedule_meeting",
            title = "Atur Jadwal Meeting",
            partnerName = "Lín Jīnglǐ (林经理)",
            partnerRole = "Manajer Proyek dari Shenzhen",
            description = "Anda perlu menyepakati hari, jam, dan durasi rapat koordinasi minggu ini melalui chat/percakapan.",
            goal = "Tanyakan waktu yang nyaman, usulkan hari & jam, lalu konfirmasi rapat tepat waktu.",
            difficultyLabel = "Pemula+"
        ),
        RoleplayScenario(
            id = "scenario_welcome_guest",
            title = "Menyambut Tamu Kantor",
            partnerName = "Wáng Nǚshì (王女士)",
            partnerRole = "Senior Partner dari Beijing",
            description = "Tamu VIP dari Tiongkok baru saja tiba di lobi kantor Anda di Indonesia setelah penerbangan panjang.",
            goal = "Sambut dengan hangat, tanyakan perjalanan mereka, dan tawarkan minuman/arahkan ke ruang rapat.",
            difficultyLabel = "Menengah"
        )
    )

    fun defaultDailyPhraseFor(profession: Profession): DailyPhrase = when (profession) {
        Profession.SALES_MARKETING -> DailyPhrase(
            hanzi = "请问您的预算大概是多少？",
            pinyin = "Qǐngwèn nín de yùsuàn dàgài shì duōshao?",
            meaningId = "Permisi, kira-kira berapa kisaran anggaran Anda?",
            contextNote = "Gunakan 大概 (dàgài = kira-kira) agar pertanyaan soal budget terdengar halus dan konsultatif.",
            exampleHanzi = "了解您的预算后，我们可以准备最合适的方案。",
            examplePinyin = "Liǎojiě nín de yùsuàn hòu, wǒmen kěyǐ zhǔnbèi zuì héshì de fāng'àn.",
            exampleMeaningId = "Setelah mengetahui anggaran Anda, kami bisa menyiapkan proposal paling sesuai.",
            professionTag = profession.label
        )
        Profession.HR_ADMIN -> DailyPhrase(
            hanzi = "请问您明天下午两点方便面试吗？",
            pinyin = "Qǐngwèn nín míngtiān xiàwǔ liǎng diǎn fāngbiàn miànshì ma?",
            meaningId = "Permisi, apakah Anda bersedia wawancara besok sore jam 2?",
            contextNote = "Frasa wajib HR untuk menjadwalkan interview kandidat berbahasa Mandarin secara profesional.",
            exampleHanzi = "好的，我会把面试链接发到您的邮箱。",
            examplePinyin = "Hǎo de, wǒ huì bǎ miànshì liànjiē fā dào nín de yóuxiāng.",
            exampleMeaningId = "Baik, saya akan mengirimkan tautan wawancara ke email Anda.",
            professionTag = profession.label
        )
        Profession.IT_PRODUCT -> DailyPhrase(
            hanzi = "这个功能预计星期五上线。",
            pinyin = "Zhège gōngnéng yùjì xīngqīwǔ shàngxiàn.",
            meaningId = "Fitur ini diperkirakan akan rilis (go-live) pada hari Jumat.",
            contextNote = "上线 (shàngxiàn) adalah istilah harian tim IT/Produk Tiongkok untuk launch atau deployment.",
            exampleHanzi = "如果测试没问题，我们准时上线。",
            examplePinyin = "Rúguǒ cèshì méi wèntí, wǒmen zhǔnshí shàngxiàn.",
            exampleMeaningId = "Jika pengujian tidak ada kendala, kita rilis tepat waktu.",
            professionTag = profession.label
        )
        Profession.OPERATIONS_SUPPLY -> DailyPhrase(
            hanzi = "请问这批货什么时候可以发货？",
            pinyin = "Qǐngwèn zhè pī huò shénme shíhou kěyǐ fāhuò?",
            meaningId = "Permisi, kapan batch barang ini bisa dikirim?",
            contextNote = "发货 (fāhuò = dispatch/ship goods) adalah kosakata inti komunikasi dengan supplier Tiongkok.",
            exampleHanzi = "发货后请把物流单号发给我。",
            examplePinyin = "Fāhuò hòu qǐng bǎ wùliú dānhào fā gěi wǒ.",
            exampleMeaningId = "Setelah dikirim, mohon kirimkan nomor resi pengirimannya kepada saya.",
            professionTag = profession.label
        )
        Profession.GENERAL -> DailyPhrase(
            hanzi = "辛苦了，文件已经收到！",
            pinyin = "Xīnkǔ le, wénjiàn yǐjīng shōudào!",
            meaningId = "Terima kasih kerja kerasnya, dokumen sudah diterima!",
            contextNote = "Kombinasi apresiasi + konfirmasi singkat yang langsung membangun citra profesional di chat kantor.",
            exampleHanzi = "我看完以后今天下午回复您。",
            examplePinyin = "Wǒ kànwán yǐhòu jīntiān xiàwǔ huífù nín.",
            exampleMeaningId = "Setelah saya baca, saya akan membalas Anda sore ini.",
            professionTag = profession.label
        )
    }

    val starterFlashcards: List<Triple<MandarinPhrase, String, String>> = listOf(
        Triple(modules[1].phrases[0], "Modul 2 • Sapaan", "Modul"),
        Triple(modules[1].phrases[2], "Modul 2 • Kartu Nama", "Modul"),
        Triple(modules[2].phrases[1], "Modul 3 • Meeting", "Modul"),
        Triple(modules[3].phrases[0], "Modul 4 • Chat Kerja", "Modul"),
        Triple(modules[3].phrases[2], "Modul 4 • Minta Tolong", "Modul"),
        Triple(modules[4].phrases[4], "Modul 5 • Jamuan", "Modul")
    )
}
