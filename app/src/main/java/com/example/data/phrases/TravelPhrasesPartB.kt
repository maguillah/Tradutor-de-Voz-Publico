package com.example.data.phrases

import com.example.data.model.TravelCategory
import com.example.data.model.TravelPhraseItem

internal val travelPhrasesPartB: List<TravelPhraseItem> = listOf(
    // COMPRAS
    TravelPhraseItem(
        id = "shop_1",
        category = TravelCategory.SHOPPING,
        portuguese = "Posso experimentar isso em um tamanho maior?",
        translations = mapOf(
            "pt" to "Posso experimentar isso em um tamanho maior?",
            "en" to "Can I try this in a larger size?",
            "es" to "¿Puedo probar esto en una talla más grande?",
            "fr" to "Puis-je l'essayer dans une taille plus grande ?",
            "it" to "Posso provarlo in una taglia più grande?",
            "de" to "Kann ich das eine Nummer größer anprobieren?",
            "ja" to "これの大きいサイズを試着できますか？",
            "ko" to "더 큰 사이즈로 입어볼 수 있을까요?",
            "zh" to "我可以试一下大一号的吗？",
            "ar" to "هل يمكنني تجربة هذا بمقاس أكبر؟",
            "ru" to "Можно примерить это на размер больше?",
            "nl" to "Mag ik deze in een maat groter passen?",
            "tr" to "Bunun bir büyük bedenini deneyebilir miyim?",
            "hi" to "क्या मैं इसे बड़े साइज़ में पहनकर देख सकता हूँ?",
            "pl" to "Czy mogę przymierzyć to w większym rozmiarze?",
            "sv" to "Kan jag prova den här i en större storlek?"
        )
    ),
    TravelPhraseItem(
        id = "shop_2",
        category = TravelCategory.SHOPPING,
        portuguese = "Você tem um desconto pagando em dinheiro?",
        translations = mapOf(
            "pt" to "Você tem um desconto pagando em dinheiro?",
            "en" to "Is there a discount if I pay with cash?",
            "es" to "¿Hay descuento si pago en efectivo?",
            "fr" to "Y a-t-il une réduction si je paie en espèces ?",
            "it" to "C'è uno sconto se pago in contanti?",
            "de" to "Gibt es einen Rabatt bei Barzahlung?",
            "ja" to "現金で払うと割引はありますか？",
            "ko" to "현금으로 내면 할인이 되나요?",
            "zh" to "付现金有折扣吗？",
            "ar" to "هل يوجد خصم عند الدفع نقداً؟",
            "ru" to "Есть ли скидка при оплате наличными?",
            "nl" to "Is er korting als ik contant betaal?",
            "tr" to "Nakit ödersem indirim var mı?",
            "hi" to "क्या नकद देने पर कोई छूट है?",
            "pl" to "Czy jest zniżka przy płatności gotówką?",
            "sv" to "Får man rabatt om man betalar kontant?"
        )
    ),

    // QUANTO CUSTA
    TravelPhraseItem(
        id = "price_1",
        category = TravelCategory.PRICE,
        portuguese = "Quanto custa isso?",
        translations = mapOf(
            "pt" to "Quanto custa isso?",
            "en" to "How much does this cost?",
            "es" to "¿Cuánto cuesta esto?",
            "fr" to "Combien ça coûte ?",
            "it" to "Quanto costa questo?",
            "de" to "Wie viel kostet das?",
            "ja" to "これはいくらですか？",
            "ko" to "이거 얼마예요?",
            "zh" to "这个多少钱？",
            "ar" to "كم سعر هذا؟",
            "ru" to "Сколько это стоит?",
            "nl" to "Hoeveel kost dit?",
            "tr" to "Bu ne kadar?",
            "hi" to "इसकी कीमत कितनी है?",
            "pl" to "Ile to kosztuje?",
            "sv" to "Hur mycket kostar det här?"
        )
    ),
    TravelPhraseItem(
        id = "price_2",
        category = TravelCategory.PRICE,
        portuguese = "Qual é o valor total?",
        translations = mapOf(
            "pt" to "Qual é o valor total?",
            "en" to "What is the total price?",
            "es" to "¿Cuál es el precio total?",
            "fr" to "Quel est le prix total ?",
            "it" to "Qual è il prezzo totale?",
            "de" to "Wie hoch ist der Gesamtpreis?",
            "ja" to "合計はいくらですか？",
            "ko" to "총 금액이 얼마인가요?",
            "zh" to "总共多少钱？",
            "ar" to "كم السعر الإجمالي؟",
            "ru" to "Какая общая сумма?",
            "nl" to "Wat is de totaalprijs?",
            "tr" to "Toplam tutar nedir?",
            "hi" to "कुल कीमत कितनी है?",
            "pl" to "Jaka jest łączna cena?",
            "sv" to "Vad blir totalpriset?"
        )
    ),

    // PEDIR AJUDA
    TravelPhraseItem(
        id = "help_1",
        category = TravelCategory.HELP,
        portuguese = "Pode me ajudar, por favor? Estou perdido.",
        translations = mapOf(
            "pt" to "Pode me ajudar, por favor? Estou perdido.",
            "en" to "Can you help me, please? I am lost.",
            "es" to "¿Puede ayudarme, por favor? Estoy perdido.",
            "fr" to "Pouvez-vous m'aider, s'il vous plaît ? Je suis perdu.",
            "it" to "Può aiutarmi, per favore? Mi sono perso.",
            "de" to "Können Sie mir bitte helfen? Ich habe mich verlaufen.",
            "ja" to "助けていただけますか？道に迷いました。",
            "ko" to "도와주실 수 있나요? 길을 잃었습니다.",
            "zh" to "能帮我一下吗？我迷路了。",
            "ar" to "هل يمكنك مساعدتي من فضلك؟ لقد ضللت الطريق.",
            "ru" to "Помогите мне, пожалуйста. Я заблудился.",
            "nl" to "Kunt u mij helpen? Ik ben verdwaald.",
            "tr" to "Bana yardım edebilir misiniz? Kayboldum.",
            "hi" to "कृपया मेरी मदद करें? मैं रास्ता भटक गया हूँ।",
            "pl" to "Czy może mi pan pomóc? Zgubiłem się.",
            "sv" to "Kan du hjälpa mig, snälla? Jag har gått vilse."
        )
    ),
    TravelPhraseItem(
        id = "help_2",
        category = TravelCategory.HELP,
        portuguese = "Pode falar mais devagar, por favor?",
        translations = mapOf(
            "pt" to "Pode falar mais devagar, por favor?",
            "en" to "Could you speak more slowly, please?",
            "es" to "¿Puede hablar más despacio, por favor?",
            "fr" to "Pouvez-vous parler plus lentement, s'il vous plaît ?",
            "it" to "Può parlare più lentamente, per favore?",
            "de" to "Könnten Sie bitte langsamer sprechen?",
            "ja" to "もう少しゆっくり話していただけますか？",
            "ko" to "조금만 더 천천히 말씀해 주시겠어요?",
            "zh" to "请说慢一点好吗？",
            "ar" to "هل يمكنك التحدث ببطء أكثر من فضلك؟",
            "ru" to "Говорите медленнее, пожалуйста.",
            "nl" to "Kunt u iets langzamer praten, alstublieft?",
            "tr" to "Daha yavaş konuşabilir misiniz, lütfen?",
            "hi" to "कृपया थोड़ा धीरे बोल सकते हैं?",
            "pl" to "Czy może pan mówić wolniej?",
            "sv" to "Kan du prata långsammare, tack?"
        )
    ),

    // EMERGÊNCIA
    TravelPhraseItem(
        id = "emerg_1",
        category = TravelCategory.EMERGENCY,
        portuguese = "Preciso de um médico com urgência!",
        translations = mapOf(
            "pt" to "Preciso de um médico com urgência!",
            "en" to "I urgently need a doctor!",
            "es" to "¡Necesito un médico urgentemente!",
            "fr" to "J'ai besoin d'un médecin de toute urgence !",
            "it" to "Ho bisogno di un medico urgentemente!",
            "de" to "Ich brauche dringend einen Arzt!",
            "ja" to "急いで医者が必要です！",
            "ko" to "급히 의사가 필요합니다!",
            "zh" to "我急需医生！",
            "ar" to "أحتاج إلى طبيب بشكل عاجل!",
            "ru" to "Мне срочно нужен врач!",
            "nl" to "Ik heb dringend een dokter nodig!",
            "tr" to "Acilen bir doktora ihtiyacım var!",
            "hi" to "मुझे तुरंत डॉक्टर की ज़रूरत है!",
            "pl" to "Pilnie potrzebuję lekarza!",
            "sv" to "Jag behöver en läkare akut!"
        )
    ),
    TravelPhraseItem(
        id = "emerg_2",
        category = TravelCategory.EMERGENCY,
        portuguese = "Por favor, chame a polícia ou uma ambulância!",
        translations = mapOf(
            "pt" to "Por favor, chame a polícia ou uma ambulância!",
            "en" to "Please call the police or an ambulance!",
            "es" to "¡Por favor, llame a la policía o a una ambulancia!",
            "fr" to "Appelez la police ou une ambulance, s'il vous plaît !",
            "it" to "Per favore, chiami la polizia o un'ambulanza!",
            "de" to "Bitte rufen Sie die Polizei oder einen Krankenwagen!",
            "ja" to "警察か救急車を呼んでください！",
            "ko" to "경찰이나 구급차를 불러주세요!",
            "zh" to "请叫警察或救护车！",
            "ar" to "من فضلك اتصل بالشرطة أو بالإسعاف!",
            "ru" to "Пожалуйста, вызовите полицию или скорую!",
            "nl" to "Bel alstublieft de politie of een ambulance!",
            "tr" to "Lütfen polisi veya ambulansı arayın!",
            "hi" to "कृपया पुलिस या एम्बुलेंस को बुलाएँ!",
            "pl" to "Proszę wezwać policję albo karetkę!",
            "sv" to "Snälla, ring polis eller ambulans!"
        )
    ),

    // BANHEIRO
    TravelPhraseItem(
        id = "bath_1",
        category = TravelCategory.BATHROOM,
        portuguese = "Onde fica o banheiro, por favor?",
        translations = mapOf(
            "pt" to "Onde fica o banheiro, por favor?",
            "en" to "Where is the restroom, please?",
            "es" to "¿Dónde está el baño, por favor?",
            "fr" to "Où sont les toilettes, s'il vous plaît ?",
            "it" to "Dov'è il bagno, per favore?",
            "de" to "Wo ist die Toilette, bitte?",
            "ja" to "トイレはどこですか？",
            "ko" to "화장실이 어디에 있나요?",
            "zh" to "请问洗手间在哪里？",
            "ar" to "أين يقع الحمام من فضلك؟",
            "ru" to "Где находится туалет, пожалуйста?",
            "nl" to "Waar is het toilet, alstublieft?",
            "tr" to "Tuvalet nerede, lütfen?",
            "hi" to "कृपया शौचालय कहाँ है?",
            "pl" to "Przepraszam, gdzie jest toaleta?",
            "sv" to "Var ligger toaletten, tack?"
        )
    ),

    // DIREÇÕES
    TravelPhraseItem(
        id = "dir_1",
        category = TravelCategory.DIRECTIONS,
        portuguese = "Pode me mostrar esse endereço no mapa?",
        translations = mapOf(
            "pt" to "Pode me mostrar esse endereço no mapa?",
            "en" to "Can you show me this address on the map?",
            "es" to "¿Puede mostrarme esta dirección en el mapa?",
            "fr" to "Pouvez-vous me montrer cette adresse sur la carte ?",
            "it" to "Può mostrarmi questo indirizzo sulla mappa?",
            "de" to "Können Sie mir diese Adresse auf der Karte zeigen?",
            "ja" to "この住所を地図で見せていただけますか？",
            "ko" to "이 주소를 지도에서 보여주실 수 있나요?",
            "zh" to "能在地图上给我指一下这个地址吗？",
            "ar" to "هل يمكنك أن تريني هذا العنوان على الخريطة؟",
            "ru" to "Можете показать этот адрес на карте?",
            "nl" to "Kunt u mij dit adres op de kaart laten zien?",
            "tr" to "Bu adresi haritada gösterebilir misiniz?",
            "hi" to "क्या आप मुझे यह पता नक़्शे पर दिखा सकते हैं?",
            "pl" to "Czy może mi pan pokazać ten adres na mapie?",
            "sv" to "Kan du visa mig den här adressen på kartan?"
        )
    ),
    TravelPhraseItem(
        id = "dir_2",
        category = TravelCategory.DIRECTIONS,
        portuguese = "Fica longe daqui ou dá para ir a pé?",
        translations = mapOf(
            "pt" to "Fica longe daqui ou dá para ir a pé?",
            "en" to "Is it far from here or can I walk there?",
            "es" to "¿Está lejos de aquí o se puede ir caminando?",
            "fr" to "Est-ce loin d'ici ou puis-je y aller à pied ?",
            "it" to "È lontano da qui o ci posso andare a piedi?",
            "de" to "Ist es weit von hier oder kann man zu Fuß gehen?",
            "ja" to "ここから遠いですか？歩いて行けますか？",
            "ko" to "여기서 먼가요, 아니면 걸어갈 수 있나요?",
            "zh" to "离这里远吗？可以走着去吗？",
            "ar" to "هل هو بعيد من هنا أم يمكن الذهاب سيراً؟",
            "ru" to "Это далеко отсюда или можно дойти пешком?",
            "nl" to "Is het ver hiervandaan of kan ik lopen?",
            "tr" to "Buradan uzak mı yoksa yürüyerek gidilebilir mi?",
            "hi" to "क्या यह यहाँ से दूर है या पैदल जा सकते हैं?",
            "pl" to "Czy to daleko stąd, czy można iść pieszo?",
            "sv" to "Är det långt härifrån eller kan man gå dit?"
        )
    )
)

object TravelPhrasesCatalog {
    val allBuiltIn: List<TravelPhraseItem> = travelPhrasesPartA + travelPhrasesPartB

    fun findOfflineTranslation(text: String, targetCode: String): String? {
        val normalized = text.trim().lowercase().trimEnd('.', '?', '!', ' ')
        return allBuiltIn.firstOrNull {
            it.portuguese.lowercase().trimEnd('.', '?', '!', ' ') == normalized
        }?.translations?.get(targetCode)
    }
}
